package com.qjh.eyehelp.ui.screen.vision

import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 数据监控：按测量时间正序取最近 12 次记录，裸眼视力与眼轴切换也由状态驱动。
 */
class DataMonitoringViewModel(
    private val repository: VisionRecordRepository = AppRepositories.visionRecord,
) : BaseViewModel() {

    enum class TrendMode { ACUITY, AXIAL }

    /** 单个数据点，左右眼可能缺失。 */
    data class ChartPoint(
        val label: String,
        val left: Float?,
        val right: Float?,
    )

    data class UiState(
        val mode: TrendMode = TrendMode.ACUITY,
        val points: List<ChartPoint> = emptyList(),
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var records: List<VisionRecordDto> = emptyList()

    fun refresh() {
        launchRequest {
            try {
                // 接口按时间倒序返回，图表需要正序
                records = repository.listAll().sortedBy { it.measuredAt }
                _state.update { state ->
                    state.copy(points = buildPoints(records, state.mode), loaded = true)
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }

    fun setMode(mode: TrendMode) {
        _state.update { it.copy(mode = mode, points = buildPoints(records, mode)) }
    }

    /** 仅保留最近 12 次记录，避免标签拥挤。 */
    private fun buildPoints(records: List<VisionRecordDto>, mode: TrendMode): List<ChartPoint> =
        records.takeLast(MAX_POINTS).map { record ->
            if (mode == TrendMode.ACUITY) {
                ChartPoint(
                    label = formatDate(record.measuredAt),
                    left = record.visualAcuityLeft.toFloat(),
                    right = record.visualAcuityRight.toFloat(),
                )
            } else {
                ChartPoint(
                    label = formatDate(record.measuredAt),
                    left = record.axialLengthLeft?.toFloat(),
                    right = record.axialLengthRight?.toFloat(),
                )
            }
        }

    private fun formatDate(raw: String): String =
        runCatching { DATE_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

    private companion object {
        const val MAX_POINTS = 12
        val DATE_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("MM-dd").withZone(ZoneId.systemDefault())
    }
}
