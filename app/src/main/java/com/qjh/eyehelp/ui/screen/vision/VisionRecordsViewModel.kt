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
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 视力档案：统一提供历史记录、趋势图和基于真实检查记录的变化参考。
 * 这里只描述已记录数据的变化，不推算未来度数。
 */
class VisionRecordsViewModel(
    private val repository: VisionRecordRepository = AppRepositories.visionRecord,
) : BaseViewModel() {

    enum class TrendMetric { VISUAL_ACUITY, AXIAL_LENGTH }

    data class ChartPoint(
        val label: String,
        val left: Float?,
        val right: Float?,
    )

    data class TrendReference(
        val sampleCount: Int,
        val spanDays: Long,
        val leftChange: Double,
        val rightChange: Double,
    )

    data class UiState(
        val records: List<VisionRecordDto> = emptyList(),
        val metric: TrendMetric = TrendMetric.VISUAL_ACUITY,
        val points: List<ChartPoint> = emptyList(),
        val trend: TrendReference? = null,
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest {
            try {
                val records = repository.listAll()
                    .sortedByDescending { parseInstant(it.measuredAt) ?: Instant.EPOCH }
                _state.update { state ->
                    state.copy(
                        records = records,
                        points = buildPoints(records, state.metric),
                        trend = buildTrend(records, state.metric),
                        loaded = true,
                    )
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }

    fun setMetric(metric: TrendMetric) {
        _state.update { state ->
            state.copy(
                metric = metric,
                points = buildPoints(state.records, metric),
                trend = buildTrend(state.records, metric),
            )
        }
    }

    /** 图表按时间正序展示最近 12 次记录，缺失的眼轴数据保持为空。 */
    private fun buildPoints(
        records: List<VisionRecordDto>,
        metric: TrendMetric,
    ): List<ChartPoint> = records
        .sortedBy { parseInstant(it.measuredAt) ?: Instant.EPOCH }
        .takeLast(MAX_CHART_POINTS)
        .map { record ->
            val (left, right) = valuesOf(record, metric)
            ChartPoint(
                label = formatDate(record.measuredAt),
                left = left?.toFloat(),
                right = right?.toFloat(),
            )
        }

    /** 至少三次左右眼均有有效数值的记录，才比较最新与最早数据。 */
    private fun buildTrend(
        records: List<VisionRecordDto>,
        metric: TrendMetric,
    ): TrendReference? {
        val validRecords = records.mapNotNull { record ->
            val measuredAt = parseInstant(record.measuredAt) ?: return@mapNotNull null
            val (left, right) = valuesOf(record, metric)
            if (left == null || right == null) {
                null
            } else {
                TrendSample(measuredAt, left, right)
            }
        }.sortedBy { it.measuredAt }
        if (validRecords.size < MIN_TREND_RECORDS) {
            return null
        }
        val first = validRecords.first()
        val latest = validRecords.last()
        return TrendReference(
            sampleCount = validRecords.size,
            spanDays = Duration.between(first.measuredAt, latest.measuredAt).toDays().coerceAtLeast(0),
            leftChange = latest.left - first.left,
            rightChange = latest.right - first.right,
        )
    }

    private fun valuesOf(
        record: VisionRecordDto,
        metric: TrendMetric,
    ): Pair<Double?, Double?> = when (metric) {
        TrendMetric.VISUAL_ACUITY -> Pair(
            record.visualAcuityLeft.takeIf { it > 0.0 },
            record.visualAcuityRight.takeIf { it > 0.0 },
        )
        TrendMetric.AXIAL_LENGTH -> Pair(
            record.axialLengthLeft?.takeIf { it > 0.0 },
            record.axialLengthRight?.takeIf { it > 0.0 },
        )
    }

    private fun parseInstant(raw: String): Instant? =
        runCatching { Instant.parse(raw) }
            .getOrElse { runCatching { OffsetDateTime.parse(raw).toInstant() }.getOrNull() }

    private fun formatDate(raw: String): String =
        parseInstant(raw)?.let { DATE_FORMATTER.format(it) } ?: raw

    private data class TrendSample(
        val measuredAt: Instant,
        val left: Double,
        val right: Double,
    )

    private companion object {
        const val MIN_TREND_RECORDS = 3
        const val MAX_CHART_POINTS = 12
        val DATE_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("MM-dd").withZone(ZoneId.systemDefault())
    }
}
