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
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * 视光中心：最近一次记录与近 12 个月趋势数据，图表控件只拿到算好的数值。
 */
class VisionCenterViewModel(
    private val repository: VisionRecordRepository = AppRepositories.visionRecord,
) : BaseViewModel() {

    enum class ChartMetric { VISUAL_ACUITY, AXIAL_LENGTH }

    /** 图表序列：X 轴为月份数字，左右眼各一组数值。 */
    data class ChartSeries(
        val monthLabels: List<String> = emptyList(),
        val leftValues: List<Float> = emptyList(),
        val rightValues: List<Float> = emptyList(),
    )

    data class UiState(
        val latestRecord: VisionRecordDto? = null,
        val metric: ChartMetric = ChartMetric.VISUAL_ACUITY,
        val chart: ChartSeries? = null,
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var records: List<VisionRecordDto> = emptyList()

    fun refresh() {
        launchRequest {
            try {
                records = repository.listAll()
                _state.update { state ->
                    val metric = if (state.loaded) state.metric else ChartMetric.VISUAL_ACUITY
                    state.copy(
                        latestRecord = records.firstOrNull(),
                        metric = metric,
                        chart = buildChart(records, metric),
                        loaded = true,
                    )
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }

    fun setMetric(metric: ChartMetric) {
        _state.update { it.copy(metric = metric, chart = buildChart(records, metric)) }
    }

    /**
     * 按自然月聚合，每月取最新一条记录，缺失月份补 0。
     */
    private fun buildChart(records: List<VisionRecordDto>, metric: ChartMetric): ChartSeries {
        val now = YearMonth.now()
        val months = (11 downTo 0).map { now.minusMonths(it.toLong()) }
        val latestByMonth = LinkedHashMap<YearMonth, VisionRecordDto>()
        records.forEach { record ->
            val month = monthOf(record.measuredAt) ?: return@forEach
            if (!latestByMonth.containsKey(month)) {
                latestByMonth[month] = record
            }
        }
        val leftValues = mutableListOf<Float>()
        val rightValues = mutableListOf<Float>()
        months.forEach { month ->
            val record = latestByMonth[month]
            val left: Double?
            val right: Double?
            if (metric == ChartMetric.VISUAL_ACUITY) {
                left = record?.visualAcuityLeft
                right = record?.visualAcuityRight
            } else {
                left = record?.axialLengthLeft
                right = record?.axialLengthRight
            }
            leftValues.add(left?.toFloat() ?: 0f)
            rightValues.add(right?.toFloat() ?: 0f)
        }
        return ChartSeries(
            monthLabels = months.map { it.monthValue.toString() },
            leftValues = leftValues,
            rightValues = rightValues,
        )
    }

    private fun monthOf(measuredAt: String): YearMonth? {
        val instant = runCatching { Instant.parse(measuredAt) }
            .getOrElse { runCatching { OffsetDateTime.parse(measuredAt).toInstant() }.getOrNull() }
            ?: return null
        return YearMonth.from(instant.atZone(ZoneId.systemDefault()))
    }
}
