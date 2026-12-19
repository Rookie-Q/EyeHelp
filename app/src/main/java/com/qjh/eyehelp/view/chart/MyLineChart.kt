package com.qjh.eyehelp.view.chart

import android.graphics.Color
import android.view.View
import com.qjh.eyehelp.R
import lecho.lib.hellocharts.formatter.SimpleLineChartValueFormatter
import lecho.lib.hellocharts.view.LineChartView
import lecho.lib.hellocharts.gesture.ContainerScrollType
import lecho.lib.hellocharts.gesture.ZoomType
import lecho.lib.hellocharts.model.*

/**
 * 折线图类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MyLineChart {

    private lateinit var mLineChart: LineChartView
    private lateinit var mAxisXLabel: String
    private lateinit var mAxisYLabel: String
    private val mAxisXValues = ArrayList<AxisValue>()
    private val mPointValue1 = ArrayList<PointValue>()
    private val mPointValue2 = ArrayList<PointValue>()

    // 坐标点显示小数点的位数，默认显示数据点的小数点后2位数
    private var mChartValueFormatter = SimpleLineChartValueFormatter(2)
    private var mLineColorString1 = "#FFCD41" // 折线1的颜色（橙色）
    private var mLineColorString2 = "#3B9BDB" // 折线2的颜色（绿色）

    fun init(
        lineChart: LineChartView,
        axisXLabel: String,
        axisXValues: ArrayList<String>,
        axisYLabel: String,
        pointValues1: ArrayList<Float>,
        pointValues2: ArrayList<Float>
    ) {
        mLineChart = lineChart
        mAxisXLabel = axisXLabel // 设置横坐标标签
        // 设置横坐标的值
        for (i in axisXValues.indices) {
            mAxisXValues.add(AxisValue(i.toFloat()).setLabel(axisXValues[i]))
        }
        mAxisYLabel = axisYLabel // 设置纵坐标标签

        // 设置line1坐标点
        for (i in pointValues1.indices) {
            mPointValue1.add(PointValue(i.toFloat(), pointValues1[i]))
        }

        // 设置line2坐标点
        for (i in pointValues2.indices) {
            mPointValue2.add(PointValue(i.toFloat(), pointValues2[i]))
        }

        initLineChart() // 初始化
    }

    fun setDecimalDigitsNumber(num: Int) {
        if (num > -1) {
            mChartValueFormatter = SimpleLineChartValueFormatter(num)
        }
    }

    fun setLineColorString(lineColorString1: String, lineColorString2: String) {
        mLineColorString1 = lineColorString1
        mLineColorString2 = lineColorString2
    }

    private fun initLineChart() {
        val lines = ArrayList<Line>()

        // region line1
        val line1 = Line(mPointValue1).setColor(Color.parseColor(mLineColorString1))
        line1.apply {
            hasLabels()
            // 折线图上每个数据点的形状
            // 这里是圆形 （有三种 ：ValueShape.SQUARE  ValueShape.CIRCLE  ValueShape.DIAMOND）
            shape = ValueShape.CIRCLE
            isCubic = false // 曲线是否平滑，即是曲线还是折线
            setHasLabels(true) // 曲线的数据坐标是否加上备注
            setHasLines(true) // 是否用线显示，如果为false 则没有曲线只有点显示
            setHasPoints(true) // 是否显示圆点，如果为false 则没有原点只有点显示（每个数据点都是个大的圆点）
            formatter = mChartValueFormatter // 显示数据点的小数点位数
            isFilled = true // 设置阴影
        }
        // endregion

        // region line2
        val line2 = Line(mPointValue2).setColor(Color.parseColor(mLineColorString2))
        line2.apply {
            shape = ValueShape.CIRCLE
            isCubic = true  // 曲线平滑
            setHasLabels(true) // 曲线的数据坐标是否加上备注
            setHasLines(true) // 是否用线显示
            setHasPoints(true) // 是否显示圆点
            formatter = mChartValueFormatter // 显示数据点的小数点后位数
            isFilled = true // 设置阴影
        }
        // endregion

        // 添加lines
        lines.add(line1)
        lines.add(line2)
        val data = LineChartData()
        data.lines = lines

        // 坐标轴
        val axisX = Axis() // X轴
        axisX.apply {
            setHasTiltedLabels(false) // X坐标轴字体是斜的显示还是直的，true是斜的显示
            textColor = Color.parseColor("#7CBD30") // 设置字体颜色
            name = mAxisXLabel // X轴名称
            textSize = 14 // 设置字体大小
            // 最多几个X轴坐标，意思就是你的缩放让X轴上数据的个数7<=x<=mAxisXValues.length
            maxLabelChars = 6
            values = mAxisXValues // 填充X轴的坐标名称
            setHasLines(true) // X轴分割线
        }
        data.axisXBottom = axisX // X轴在底部，顶部：setAxisXTop(axisX)

        // Y轴是根据数据的大小自动设置Y轴上限
        val axisY = Axis()  // Y轴
        axisY.apply {
            name = mAxisYLabel // Y轴标注
            textSize = 14 // 设置字体大小
            textColor = Color.parseColor("#7CBD30") // 设置字体颜色
        }
        data.axisYLeft = axisY  // Y轴设置在左边，右边：setAxisYRight(axisY)

        // 设置行为属性，支持缩放、滑动以及平移
        mLineChart.apply {
            isInteractive = true
            zoomType = ZoomType.HORIZONTAL
            maxZoom = 2.toFloat() // 最大方法比例
            setContainerScrollEnabled(true, ContainerScrollType.HORIZONTAL)
            lineChartData = data
            visibility = View.VISIBLE
            setBackgroundColor(Color.WHITE)
            setBackgroundResource(R.drawable.btn_background_white)
        }

        // 注：下面的7，10只是代表一个数字去类比而已
        // 当时是为了解决X轴固定数据个数。
        // 见（http:// forum.xda-developers.com/tools/programming/library-hellocharts-charting-library-t2904456/page2）;
        val v = Viewport(mLineChart.maximumViewport)
        v.left = 0f
        v.right = 7f
        mLineChart.currentViewport = v
    }
}