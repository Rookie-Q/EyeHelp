package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.components.EyeLineChart
import com.qjh.eyehelp.ui.components.LineChartSeries
import com.qjh.eyehelp.ui.screen.vision.VisionRecordsViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val LeftEyeColor = Color(0xFFFFCD41)
private val RightEyeColor = Color(0xFF3B9BDB)
private val EYE_VALUE_COLUMN_WIDTH = 88.dp

/** 视力档案：最近检查、真实历史趋势、变化参考与记录列表。 */
@Composable
fun VisionRecordsScreen(
    state: VisionRecordsViewModel.UiState,
    onMessageClick: () -> Unit,
    onAddRecord: () -> Unit,
    onMetricChange: (VisionRecordsViewModel.TrendMetric) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
        contentPadding = PaddingValues(bottom = EyeHelpSpacing.xl),
    ) {
        item {
            EyeHelpTopBar(
                title = stringResource(R.string.txt_visionRecords),
                onMessageClick = onMessageClick,
            )
        }
        item {
            EyeHelpPrimaryButton(
                text = stringResource(R.string.vision_record_add),
                onClick = onAddRecord,
                modifier = Modifier.padding(
                    horizontal = EyeHelpSpacing.screenHorizontal,
                    vertical = EyeHelpSpacing.md,
                ),
            )
        }
        item { LatestRecordCard(record = state.records.firstOrNull(), loaded = state.loaded) }
        item {
            TrendCard(
                state = state,
                onMetricChange = onMetricChange,
            )
        }
        item { TrendReferenceCard(trend = state.trend) }
        item {
            Text(
                text = stringResource(R.string.vision_history_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Neutral900,
                modifier = Modifier.padding(
                    horizontal = EyeHelpSpacing.screenHorizontal,
                    vertical = EyeHelpSpacing.md,
                ),
            )
        }
        if (state.loaded && state.records.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.txt_visionRecordsEmpty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    modifier = Modifier.padding(horizontal = EyeHelpSpacing.screenHorizontal),
                )
            }
        } else {
            items(state.records, key = { it.id }) { record ->
                HistoryRecordCard(record = record)
            }
        }
    }
}

@Composable
private fun LatestRecordCard(record: VisionRecordDto?, loaded: Boolean) {
    SectionCard {
        Text(
            text = stringResource(R.string.vision_latest_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        if (record == null) {
            Text(
                text = stringResource(
                    if (loaded) R.string.home_vision_empty else R.string.home_vision_loading,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
        } else {
            Text(
                text = formatRecordDate(record.measuredAt),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            MetricTableHeader()
            MetricRow(labelRes = R.string.txt_visualAcuity, left = record.visualAcuityLeft, right = record.visualAcuityRight)
            MetricRow(labelRes = R.string.txt_correctedVision, left = record.correctedVisionLeft, right = record.correctedVisionRight)
            MetricRow(labelRes = R.string.txt_axialLength, left = record.axialLengthLeft, right = record.axialLengthRight)
            MetricRow(labelRes = R.string.txt_intraocularPressure, left = record.intraocularPressureLeft, right = record.intraocularPressureRight)
        }
    }
}

@Composable
private fun TrendCard(
    state: VisionRecordsViewModel.UiState,
    onMetricChange: (VisionRecordsViewModel.TrendMetric) -> Unit,
) {
    SectionCard {
        Text(
            text = stringResource(R.string.vision_trend_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm)) {
            MetricChip(
                label = stringResource(R.string.txt_visualAcuity),
                selected = state.metric == VisionRecordsViewModel.TrendMetric.VISUAL_ACUITY,
                onClick = { onMetricChange(VisionRecordsViewModel.TrendMetric.VISUAL_ACUITY) },
            )
            MetricChip(
                label = stringResource(R.string.txt_axialLength),
                selected = state.metric == VisionRecordsViewModel.TrendMetric.AXIAL_LENGTH,
                onClick = { onMetricChange(VisionRecordsViewModel.TrendMetric.AXIAL_LENGTH) },
            )
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.lg)) {
            Text(text = stringResource(R.string.txt_chartLeftEye), color = LeftEyeColor, style = MaterialTheme.typography.labelMedium)
            Text(text = stringResource(R.string.txt_chartRightEye), color = RightEyeColor, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        if (state.points.any { it.left != null || it.right != null }) {
            EyeLineChart(
                xLabels = state.points.map { it.label },
                series = listOf(
                    LineChartSeries(
                        color = LeftEyeColor,
                        values = state.points.map { it.left },
                        showLabels = false,
                    ),
                    LineChartSeries(
                        color = RightEyeColor,
                        values = state.points.map { it.right },
                        showLabels = false,
                    ),
                ),
                decimals = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
            )
        } else {
            Text(
                text = stringResource(R.string.txt_dataMonitoringEmpty),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral400,
                modifier = Modifier.padding(vertical = EyeHelpSpacing.xxl),
            )
        }
    }
}

@Composable
private fun TrendReferenceCard(trend: VisionRecordsViewModel.TrendReference?) {
    SectionCard {
        Text(
            text = stringResource(R.string.vision_trend_reference_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        Text(
            text = if (trend == null) {
                stringResource(R.string.vision_trend_insufficient)
            } else {
                stringResource(
                    R.string.vision_trend_summary,
                    trend.sampleCount,
                    trend.spanDays,
                    changeText(trend.leftChange),
                    changeText(trend.rightChange),
                )
            },
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral700,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
        Text(
            text = stringResource(R.string.vision_trend_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = Neutral500,
        )
    }
}

@Composable
private fun HistoryRecordCard(record: VisionRecordDto) {
    SectionCard {
        Text(
            text = formatRecordDate(record.measuredAt),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
        MetricTableHeader()
        MetricRow(labelRes = R.string.txt_visualAcuity, left = record.visualAcuityLeft, right = record.visualAcuityRight)
        if (record.correctedVisionLeft != null || record.correctedVisionRight != null) {
            MetricRow(labelRes = R.string.txt_correctedVision, left = record.correctedVisionLeft, right = record.correctedVisionRight)
        }
        if (record.axialLengthLeft != null || record.axialLengthRight != null) {
            MetricRow(labelRes = R.string.txt_axialLength, left = record.axialLengthLeft, right = record.axialLengthRight)
        }
        if (record.intraocularPressureLeft != null || record.intraocularPressureRight != null) {
            MetricRow(labelRes = R.string.txt_intraocularPressure, left = record.intraocularPressureLeft, right = record.intraocularPressureRight)
        }
    }
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.xs,
            ),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(EyeHelpSpacing.cardPadding),
            content = content,
        )
    }
}

@Composable
private fun MetricTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = EyeHelpSpacing.xs, bottom = EyeHelpSpacing.xs),
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.vision_left_eye_label),
            style = MaterialTheme.typography.labelMedium,
            color = Neutral500,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(EYE_VALUE_COLUMN_WIDTH),
        )
        Text(
            text = stringResource(R.string.vision_right_eye_label),
            style = MaterialTheme.typography.labelMedium,
            color = Neutral500,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(EYE_VALUE_COLUMN_WIDTH),
        )
    }
}

@Composable
private fun MetricRow(labelRes: Int, left: Double?, right: Double?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = EyeHelpSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = Neutral700,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = left?.toString() ?: stringResource(R.string.txt_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = Teal600,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(EYE_VALUE_COLUMN_WIDTH),
        )
        Text(
            text = right?.toString() ?: stringResource(R.string.txt_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = Teal600,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(EYE_VALUE_COLUMN_WIDTH),
        )
    }
}

@Composable
private fun MetricChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .background(if (selected) Teal600 else White, CircleShape)
            .border(1.dp, if (selected) Teal600 else Neutral200, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = EyeHelpSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) White else Neutral700,
        )
    }
}

@Composable
private fun changeText(change: Double): String {
    val value = String.format(LocalLocale.current.platformLocale, "%.2f", abs(change))
    return when {
        abs(change) < 0.005 -> stringResource(R.string.vision_change_stable)
        change > 0 -> stringResource(R.string.vision_change_up, value)
        else -> stringResource(R.string.vision_change_down, value)
    }
}

private fun formatRecordDate(raw: String): String =
    runCatching { RECORD_DATE_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

private val RECORD_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
