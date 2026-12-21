package com.qjh.eyehelp.ui.screen.prediction

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeLineChart
import com.qjh.eyehelp.ui.components.LineChartSeries
import com.qjh.eyehelp.ui.theme.Blue100
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal700
import com.qjh.eyehelp.ui.theme.White

// 两条折线颜色沿用旧版近视预测结果图表配色
private val BaselineColor = Color(0xFFF04937)
private val PredictedColor = Color(0xFF458DFB)

/**
 * 近视预测结果：说明配图 + 无干预/干预后度数折线 + 结论说明卡片。
 * 数据全部来自服务端预测结果，由 Activity 通过 Intent 额外项传入。
 */
@Composable
fun MyopiaPredictionResultScreen(
    initialAge: Int,
    initialDegree: Int,
    nextYearDegree: Int,
    degreeAt18: Int,
    ages: List<Int>,
    baselineSeries: List<Int>,
    predictedSeries: List<Int>,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Blue100),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_myopiaPrediction),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Image(
                painter = painterResource(R.drawable.bg_myopia_prediction_result_header),
                contentDescription = stringResource(R.string.cd_prediction_result_header),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            )
            EyeLineChart(
                xLabels = ages.map { it.toString() },
                series = listOf(
                    // 第一条：无干预基准，折线连接
                    LineChartSeries(
                        color = BaselineColor,
                        values = baselineSeries.map { it.toFloat() },
                        filled = true,
                    ),
                    // 第二条：干预后预测，平滑连接
                    LineChartSeries(
                        color = PredictedColor,
                        values = predictedSeries.map { it.toFloat() },
                        filled = true,
                        smooth = true,
                    ),
                ),
                axisXName = stringResource(R.string.txt_axisXLabel_age),
                axisYName = stringResource(R.string.txt_axisYLabel_degree),
                decimals = 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(horizontal = EyeHelpSpacing.sm, vertical = EyeHelpSpacing.sm)
                    .background(White, EyeHelpShapes.large)
                    .padding(EyeHelpSpacing.sm),
            )
            ExplanationSectionTitle(titleRes = R.string.txt_explanation)
            ExplanationCard(
                initialAge = initialAge,
                initialDegree = initialDegree,
                nextYearDegree = nextYearDegree,
                degreeAt18 = degreeAt18,
            )
            Text(
                text = stringResource(R.string.txt_explanation_note),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                modifier = Modifier.padding(
                    start = EyeHelpSpacing.xxl,
                    end = EyeHelpSpacing.xxl,
                    top = EyeHelpSpacing.md,
                    bottom = EyeHelpSpacing.lg,
                ),
            )
        }
    }
}

/** 区块标题：蓝色竖条 + 标题 + 下划线，沿用旧版卡片标题样式 */
@Composable
private fun ExplanationSectionTitle(@StringRes titleRes: Int) {
    Column(
        modifier = Modifier.padding(
            start = EyeHelpSpacing.screenHorizontal,
            top = EyeHelpSpacing.md,
            end = EyeHelpSpacing.screenHorizontal,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .background(Blue500, EyeHelpShapes.extraSmall),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleLarge,
                color = Neutral900,
            )
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        HorizontalDivider(thickness = 2.dp, color = Neutral100)
    }
}

/** 结论卡片：当前年龄与度数 + 次年预估度数 + 18 岁预估度数 */
@Composable
private fun ExplanationCard(
    initialAge: Int,
    initialDegree: Int,
    nextYearDegree: Int,
    degreeAt18: Int,
) {
    val ageSuffix = stringResource(R.string.txt_ageSuffix)
    val degreeUnit = stringResource(R.string.txt_degree)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.md,
            ),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row(
                modifier = Modifier
                    .background(Teal100, EyeHelpShapes.small)
                    .padding(horizontal = EyeHelpSpacing.md, vertical = EyeHelpSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.txt_explanation_age),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Teal700,
                )
                EmphasisText(text = "$initialAge$ageSuffix")
                Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
                Text(
                    text = stringResource(R.string.txt_explanation_degree),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Teal700,
                )
                EmphasisText(text = "$initialDegree$degreeUnit")
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            Text(
                text = stringResource(R.string.txt_explanation_1),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            DegreeLine(
                labelRes = R.string.txt_explanation_2,
                degree = nextYearDegree,
                unit = degreeUnit,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            DegreeLine(
                labelRes = R.string.txt_explanation_3,
                degree = degreeAt18,
                unit = degreeUnit,
            )
        }
    }
}

/** 一行结论：说明文案 + 红色预估度数 + 度数单位 */
@Composable
private fun DegreeLine(@StringRes labelRes: Int, degree: Int, unit: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        EmphasisText(text = degree.toString())
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Text(
            text = unit,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
        )
    }
}

/** 需要强调的数值：红色加粗，与旧版一致 */
@Composable
private fun EmphasisText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = Red500,
        modifier = Modifier.padding(start = EyeHelpSpacing.xs),
    )
}
