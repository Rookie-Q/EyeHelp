package com.qjh.eyehelp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * 折线图的一条折线：values 与 xLabels 按下标一一对齐，null 表示该点缺失（断线）。
 */
data class LineChartSeries(
    val color: Color,
    val values: List<Float?>,
    val filled: Boolean = false,
    val smooth: Boolean = false,
    val showLabels: Boolean = true,
)

// 图表配色沿用旧版青色系，迁移前后视觉一致
private val AxisTextColor = Color(0xFF7CBD30)
private val AxisLineColor = Color(0x4D7CBD30)
private val GridColor = Color(0x1F000000)

/**
 * 轻量折线图：纯 Canvas 绘制双折线、虚线网格、Y 轴刻度、X 轴标签、数据点标注与区域填充。
 * 刻度算法与旧版 EyeLineChartView 一致，页面迁移时只替换渲染层。
 */
@Composable
fun EyeLineChart(
    xLabels: List<String>,
    series: List<LineChartSeries>,
    modifier: Modifier = Modifier,
    axisXName: String = "",
    axisYName: String = "",
    decimals: Int = 2,
) {
    val measurer = rememberTextMeasurer()
    val axisStyle = TextStyle(color = AxisTextColor, fontSize = 11.sp)

    Canvas(modifier = modifier) {
        val allValues = series.flatMap { item -> item.values.filterNotNull() }
        if (xLabels.isEmpty() || allValues.isEmpty()) {
            return@Canvas
        }
        val range = buildAxisRange(
            allValues.minOrNull() ?: return@Canvas,
            allValues.maxOrNull() ?: return@Canvas,
        )
        val tickDigits = tickDecimals(range.step, decimals)
        val axisTextHeight = measurer.measure(AnnotatedString("0"), axisStyle).size.height.toFloat()

        // 绘图区：左留 Y 轴刻度宽，上留数值标注，下留 X 轴标签与轴名
        val plotLeft = maxTickLabelWidth(measurer, axisStyle, range, tickDigits) + 10.dp.toPx()
        val plotTop = axisTextHeight + 10.dp.toPx()
        val plotRight = size.width - 12.dp.toPx()
        val plotBottom = size.height -
            (axisTextHeight + 20.dp.toPx() + if (axisXName.isNotEmpty()) axisTextHeight else 0f)
        if (plotRight <= plotLeft || plotBottom <= plotTop) {
            return@Canvas
        }

        val yOf = { value: Float ->
            plotBottom - (value - range.start) / range.span * (plotBottom - plotTop)
        }
        val xOf = { index: Int -> xAt(index, xLabels.size, plotLeft, plotRight) }
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))

        // 横向网格与 Y 轴刻度
        var tick = range.start
        while (tick <= range.end + range.step / 1000f) {
            val y = yOf(tick)
            drawLine(GridColor, Offset(plotLeft, y), Offset(plotRight, y), 1.dp.toPx(), pathEffect = dash)
            val layout = measurer.measure(AnnotatedString(format(tick, tickDigits)), axisStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    plotLeft - 6.dp.toPx() - layout.size.width,
                    y - layout.size.height / 2f,
                ),
            )
            tick += range.step
        }
        drawLine(AxisLineColor, Offset(plotLeft, plotTop), Offset(plotLeft, plotBottom), 1.dp.toPx())
        if (axisYName.isNotEmpty()) {
            val layout = measurer.measure(AnnotatedString(axisYName), axisStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(2.dp.toPx(), plotTop - 4.dp.toPx() - layout.size.height),
            )
        }

        // X 轴与月份标签：标签过密时隔点显示，避免文字重叠
        drawLine(AxisLineColor, Offset(plotLeft, plotBottom), Offset(plotRight, plotBottom), 1.dp.toPx())
        val labelStep = when {
            xLabels.size <= 7 -> 1
            xLabels.size <= 14 -> 2
            else -> (xLabels.size / 7f).toInt()
        }
        xLabels.forEachIndexed { index, label ->
            if (index % labelStep == 0 || index == xLabels.lastIndex) {
                val layout = measurer.measure(AnnotatedString(label), axisStyle)
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        xOf(index) - layout.size.width / 2f,
                        plotBottom + 4.dp.toPx(),
                    ),
                )
            }
        }
        if (axisXName.isNotEmpty()) {
            val layout = measurer.measure(AnnotatedString(axisXName), axisStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    (plotLeft + plotRight) / 2f - layout.size.width / 2f,
                    plotBottom + 8.dp.toPx() + axisTextHeight,
                ),
            )
        }

        // 折线、区域填充、数据点与数值标注
        series.forEach { item ->
            val points = item.values.mapIndexedNotNull { index, value ->
                value?.let { index to yOf(it) }
            }
            if (points.isEmpty()) {
                return@forEach
            }
            val linePath = Path()
            points.forEachIndexed { i, (index, y) ->
                val x = xOf(index)
                if (i == 0) {
                    linePath.moveTo(x, y)
                } else if (item.smooth) {
                    val (prevIndex, prevY) = points[i - 1]
                    val prevX = xOf(prevIndex)
                    val midX = (prevX + x) / 2f
                    linePath.cubicTo(midX, prevY, midX, y, x, y)
                } else {
                    linePath.lineTo(x, y)
                }
            }
            if (item.filled) {
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(xOf(points.last().first), plotBottom)
                    lineTo(xOf(points.first().first), plotBottom)
                    close()
                }
                drawPath(fillPath, item.color.copy(alpha = 0.16f))
            }
            drawPath(
                path = linePath,
                color = item.color,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            val radius = 3.5.dp.toPx()
            val labelStyle = TextStyle(color = item.color, fontSize = 9.sp)
            points.forEach { (index, y) ->
                val x = xOf(index)
                drawCircle(item.color, radius = radius, center = Offset(x, y))
                if (item.showLabels) {
                    val value = item.values[index] ?: return@forEach
                    val layout = measurer.measure(AnnotatedString(format(value, decimals)), labelStyle)
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            x - layout.size.width / 2f,
                            y - radius - 4.dp.toPx() - layout.size.height,
                        ),
                    )
                }
            }
        }
    }
}

/** 无标签时返回绘图区中点；只有一个数据点时居中；否则按等距分布 */
private fun xAt(index: Int, count: Int, left: Float, right: Float): Float =
    if (count <= 1) {
        (left + right) / 2f
    } else {
        left + (right - left) / (count - 1) * index
    }

private fun format(value: Float, digits: Int): String = String.format("%.${digits}f", value)

/** 步长小于 1 时按步长保留小数位，保证相邻刻度文字不重复 */
private fun tickDecimals(step: Float, decimals: Int): Int {
    var digits = 0
    var scaled = step
    while (scaled < 1f - 0.0001f && digits < 4) {
        scaled *= 10f
        digits++
    }
    return maxOf(digits, decimals)
}

private fun maxTickLabelWidth(
    measurer: TextMeasurer,
    style: TextStyle,
    range: AxisRange,
    tickDigits: Int,
): Int {
    var maxWidth = 0
    var value = range.start
    while (value <= range.end + range.step / 1000f) {
        val width = measurer.measure(AnnotatedString(format(value, tickDigits)), style).size.width
        if (width > maxWidth) {
            maxWidth = width
        }
        value += range.step
    }
    return maxWidth
}

private data class AxisRange(val start: Float, val end: Float, val step: Float) {
    val span: Float get() = (end - start).takeIf { it > 0f } ?: 1f
}

/**
 * 计算 Y 轴范围与刻度间隔：按数据范围取 1/2/5 的整数倍刻度，并上下取整到刻度线。
 */
private fun buildAxisRange(min: Float, max: Float): AxisRange {
    var lower = min
    var upper = max
    if (abs(upper - lower) < 0.0001f) {
        lower -= 1f
        upper += 1f
    }
    val padding = (upper - lower) * 0.08f
    lower -= padding
    upper += padding

    val targetTicks = 5
    var step = niceStep((upper - lower) / targetTicks)
    // 刻度过密时放大步长，保证最多 7 条刻度线
    var ticks = ((ceil(upper / step) - floor(lower / step)) + 1).toInt()
    while (ticks > 7) {
        step = niceStep(step * 1.6f)
        ticks = ((ceil(upper / step) - floor(lower / step)) + 1).toInt()
    }
    return AxisRange(floor(lower / step) * step, ceil(upper / step) * step, step)
}

private fun niceStep(raw: Float): Float {
    if (raw <= 0f) {
        return 1f
    }
    val magnitude = 10f.pow(floor(log10(raw)))
    val normalized = raw / magnitude
    val nice = when {
        normalized <= 1f -> 1f
        normalized <= 2f -> 2f
        normalized <= 5f -> 5f
        else -> 10f
    }
    return nice * magnitude
}
