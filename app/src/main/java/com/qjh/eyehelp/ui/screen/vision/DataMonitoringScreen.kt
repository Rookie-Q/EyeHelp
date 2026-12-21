package com.qjh.eyehelp.ui.screen.vision

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeLineChart
import com.qjh.eyehelp.ui.components.LineChartSeries
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.LeafGreen
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

// 左右眼折线颜色沿用旧版数据监控图表配色
private val LeftTrendColor = Color(0xFF2E7D32)
private val RightTrendColor = Color(0xFF1976D2)

/**
 * 数据监控：裸眼视力 / 眼轴长度趋势切换 + 双折线趋势图 + 近视预测入口。
 * 只负责渲染，取数与模式切换由 DataMonitoringViewModel 完成。
 */
@Composable
fun DataMonitoringScreen(
    state: DataMonitoringViewModel.UiState,
    onBack: () -> Unit,
    onModeChange: (DataMonitoringViewModel.TrendMode) -> Unit,
    onPredictionClick: () -> Unit,
) {
    val hasData = state.points.any { it.left != null || it.right != null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_dataMonitoring),
            onBack = onBack,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = EyeHelpSpacing.screenHorizontal,
                    top = EyeHelpSpacing.md,
                    end = EyeHelpSpacing.screenHorizontal,
                ),
            horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
        ) {
            TrendButton(
                labelRes = R.string.txt_acuityTrend,
                selected = state.mode == DataMonitoringViewModel.TrendMode.ACUITY,
                onClick = { onModeChange(DataMonitoringViewModel.TrendMode.ACUITY) },
                modifier = Modifier.weight(1f),
            )
            TrendButton(
                labelRes = R.string.txt_axialTrend,
                selected = state.mode == DataMonitoringViewModel.TrendMode.AXIAL,
                onClick = { onModeChange(DataMonitoringViewModel.TrendMode.AXIAL) },
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = EyeHelpSpacing.md),
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.txt_chartLeftEye),
                style = MaterialTheme.typography.labelMedium,
                color = LeftTrendColor,
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.lg))
            Text(
                text = stringResource(R.string.txt_chartRightEye),
                style = MaterialTheme.typography.labelMedium,
                color = RightTrendColor,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(EyeHelpSpacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            when {
                hasData -> EyeLineChart(
                    xLabels = state.points.map { it.label },
                    series = listOf(
                        // 左右眼各一条折线，缺失的点自动断开；数值标注过于密集，这里只画点
                        LineChartSeries(
                            color = LeftTrendColor,
                            values = state.points.map { it.left },
                            showLabels = false,
                        ),
                        LineChartSeries(
                            color = RightTrendColor,
                            values = state.points.map { it.right },
                            showLabels = false,
                        ),
                    ),
                    decimals = 1,
                    modifier = Modifier.fillMaxSize(),
                )
                state.loaded -> Text(
                    text = stringResource(R.string.txt_dataMonitoringEmpty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Neutral400,
                )
                else -> Unit
            }
        }
        PredictionEntry(onClick = onPredictionClick)
    }
}

/** 趋势指标切换按钮：选中实心青绿，未选中浅灰 */
@Composable
private fun TrendButton(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .background(if (selected) Teal600 else Neutral200, EyeHelpShapes.medium)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) White else Neutral700,
        )
    }
}

/** 近视预测入口卡：绿色底 + 图标 + 白色标题 */
@Composable
private fun PredictionEntry(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.lg,
            )
            .height(72.dp)
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.large,
        color = LeafGreen,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EyeHelpSpacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.bg_myopia_prediction),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
            Text(
                text = stringResource(R.string.txt_myopiaPrediction),
                style = MaterialTheme.typography.titleLarge,
                color = White,
            )
        }
    }
}
