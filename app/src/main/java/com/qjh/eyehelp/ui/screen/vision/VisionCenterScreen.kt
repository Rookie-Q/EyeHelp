package com.qjh.eyehelp.ui.screen.vision

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeLineChart
import com.qjh.eyehelp.ui.components.LineChartSeries
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

// 左右眼折线颜色沿用旧版图表配色
private val LeftEyeColor = Color(0xFFFFCD41)
private val RightEyeColor = Color(0xFF3B9BDB)

/**
 * 视光中心：最近一次基础视力信息 + 近 12 个月趋势图。
 * 只负责渲染，数据聚合与指标切换由 VisionCenterViewModel 完成。
 */
@Composable
fun VisionCenterScreen(
    state: VisionCenterViewModel.UiState,
    onBack: () -> Unit,
    onMetricChange: (VisionCenterViewModel.ChartMetric) -> Unit,
    onModifyClick: () -> Unit,
) {
    val record = state.latestRecord

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_visionCenter),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            SectionHeader(
                titleRes = R.string.txt_basicVisionInfo,
                actionRes = R.string.txt_modify,
                onAction = onModifyClick,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EyeHelpShapes.large,
                color = White,
                shadowElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
                    MetricRow(
                        labelRes = R.string.txt_visualAcuity_colon,
                        left = record?.visualAcuityLeft,
                        right = record?.visualAcuityRight,
                    )
                    MetricRow(
                        labelRes = R.string.txt_correctedVision_colon,
                        left = record?.correctedVisionLeft,
                        right = record?.correctedVisionRight,
                    )
                    MetricRow(
                        labelRes = R.string.txt_axialLength_colon,
                        left = record?.axialLengthLeft,
                        right = record?.axialLengthRight,
                    )
                    MetricRow(
                        labelRes = R.string.txt_intraocularPressure_colon,
                        left = record?.intraocularPressureLeft,
                        right = record?.intraocularPressureRight,
                    )
                }
            }

            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            Text(
                text = stringResource(R.string.txt_visualTrendChart),
                style = MaterialTheme.typography.titleMedium,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            MetricSelector(metric = state.metric, onMetricChange = onMetricChange)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            ChartLegend()
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = stringResource(R.string.txt_showAllData),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral400,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            EyeLineChart(
                xLabels = state.chart?.monthLabels.orEmpty(),
                series = listOf(
                    LineChartSeries(
                        color = LeftEyeColor,
                        values = state.chart?.leftValues.orEmpty(),
                        filled = true,
                    ),
                    LineChartSeries(
                        color = RightEyeColor,
                        values = state.chart?.rightValues.orEmpty(),
                        filled = true,
                        smooth = true,
                    ),
                ),
                axisXName = stringResource(R.string.txt_axisXLabel_month),
                axisYName = stringResource(
                    when (state.metric) {
                        VisionCenterViewModel.ChartMetric.VISUAL_ACUITY -> R.string.txt_visualAcuity
                        VisionCenterViewModel.ChartMetric.AXIAL_LENGTH -> R.string.txt_axialLength
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(White, EyeHelpShapes.large)
                    .padding(EyeHelpSpacing.sm),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}

/** 区块标题 + 右侧文字操作（如“修改”） */
@Composable
private fun SectionHeader(
    @StringRes titleRes: Int,
    @StringRes actionRes: Int? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        if (actionRes != null && onAction != null) {
            Text(
                text = stringResource(actionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = Red500,
                modifier = Modifier.clickable(onClick = onAction),
            )
        }
    }
}

/** 一项基础视力信息：左侧指标名，右侧左右眼取值 */
@Composable
private fun MetricRow(@StringRes labelRes: Int, left: Double?, right: Double?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = EyeHelpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.weight(1f))
        EyeValue(label = stringResource(R.string.txt_leftEye), value = left)
        Spacer(modifier = Modifier.width(10.dp))
        EyeValue(label = stringResource(R.string.txt_rightEye), value = right)
    }
}

@Composable
private fun EyeValue(label: String, value: Double?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Neutral700,
        )
        Text(
            text = value?.toString() ?: stringResource(R.string.txt_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = Teal600,
        )
    }
}

/** 趋势指标切换：裸眼视力 / 眼轴长度 */
@Composable
private fun MetricSelector(
    metric: VisionCenterViewModel.ChartMetric,
    onMetricChange: (VisionCenterViewModel.ChartMetric) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm)) {
        MetricChip(
            label = stringResource(R.string.txt_visualAcuity),
            selected = metric == VisionCenterViewModel.ChartMetric.VISUAL_ACUITY,
            onClick = { onMetricChange(VisionCenterViewModel.ChartMetric.VISUAL_ACUITY) },
        )
        MetricChip(
            label = stringResource(R.string.txt_axialLength),
            selected = metric == VisionCenterViewModel.ChartMetric.AXIAL_LENGTH,
            onClick = { onMetricChange(VisionCenterViewModel.ChartMetric.AXIAL_LENGTH) },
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
            .padding(horizontal = EyeHelpSpacing.lg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) White else Neutral700,
        )
    }
}

/** 图例：左眼橙色、右眼蓝色，与图表折线颜色一致 */
@Composable
private fun ChartLegend() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LegendItem(labelRes = R.string.txt_leftEye, color = LeftEyeColor)
        Spacer(modifier = Modifier.width(EyeHelpSpacing.lg))
        LegendItem(labelRes = R.string.txt_rightEye, color = RightEyeColor)
    }
}

@Composable
private fun LegendItem(@StringRes labelRes: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(color, CircleShape),
        )
    }
}
