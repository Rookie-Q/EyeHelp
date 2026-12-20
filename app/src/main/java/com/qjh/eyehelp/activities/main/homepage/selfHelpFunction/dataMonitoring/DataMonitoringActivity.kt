package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.csdn.roundview.RoundRelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch
import lecho.lib.hellocharts.model.Axis
import lecho.lib.hellocharts.model.AxisValue
import lecho.lib.hellocharts.model.Line
import lecho.lib.hellocharts.model.LineChartData
import lecho.lib.hellocharts.model.PointValue
import lecho.lib.hellocharts.model.Viewport
import lecho.lib.hellocharts.view.LineChartView
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 数据监控Activity（基于服务端视力记录绘制趋势图）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class DataMonitoringActivity : BaseActivity() {

    private enum class TrendMode { ACUITY, AXIAL }

    private lateinit var mTbvDataMonitoring: TitleBackView
    private lateinit var mBtnMyopiaPrediction: RoundRelativeLayout
    private lateinit var mBtnAcuityTrend: Button
    private lateinit var mBtnAxialTrend: Button
    private lateinit var mChart: LineChartView
    private lateinit var mTvEmpty: TextView

    private val visionRecordRepository = VisionRecordRepository()
    private val dateFormatter =
        DateTimeFormatter.ofPattern("MM-dd").withZone(ZoneId.systemDefault())
    private var mode = TrendMode.ACUITY
    private var records: List<VisionRecordDto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_monitoring)

        // mTbvDataMonitoring
        mTbvDataMonitoring = findViewById(R.id.tbv_dataMonitoring)
        mTbvDataMonitoring.setTitle(getString(R.string.title_dataMonitoring)) // 设置标题为“数据监控”

        // mBtnMyopiaPrediction
        mBtnMyopiaPrediction = findViewById(R.id.btn_myopiaPrediction)
        mBtnMyopiaPrediction.setOnClickListener {
            val intent = Intent(this, MyopiaPredictionActivity::class.java)
            startActivity(intent) // 打开“近视预测”窗口
        }

        mBtnAcuityTrend = findViewById(R.id.btn_acuityTrend)
        mBtnAxialTrend = findViewById(R.id.btn_axialTrend)
        mChart = findViewById(R.id.chart_dataMonitoring)
        mTvEmpty = findViewById(R.id.tv_dataMonitoring_empty)

        mBtnAcuityTrend.setOnClickListener {
            mode = TrendMode.ACUITY
            renderChart()
        }
        mBtnAxialTrend.setOnClickListener {
            mode = TrendMode.AXIAL
            renderChart()
        }

        loadRecords()
    }

    private fun loadRecords() {
        lifecycleScope.launch {
            records = try {
                // 接口按时间倒序返回，图表需要正序
                visionRecordRepository.listAll().sortedBy { it.measuredAt }
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@DataMonitoringActivity,
                    e.message ?: getString(R.string.txt_dataMonitoringEmpty)
                )
                emptyList()
            }
            renderChart()
        }
    }

    private fun renderChart() {
        mBtnAcuityTrend.alpha = if (mode == TrendMode.ACUITY) 1f else 0.5f
        mBtnAxialTrend.alpha = if (mode == TrendMode.AXIAL) 1f else 0.5f

        // 仅保留最近 12 次记录，避免标签拥挤
        val visible = records.takeLast(12)
        if (visible.isEmpty()) {
            mChart.visibility = View.GONE
            mTvEmpty.visibility = View.VISIBLE
            return
        }

        val leftValues = ArrayList<PointValue>()
        val rightValues = ArrayList<PointValue>()
        visible.forEachIndexed { index, record ->
            val left: Double?
            val right: Double?
            if (mode == TrendMode.ACUITY) {
                left = record.visualAcuityLeft
                right = record.visualAcuityRight
            } else {
                left = record.axialLengthLeft
                right = record.axialLengthRight
            }
            left?.let { leftValues.add(PointValue(index.toFloat(), it.toFloat())) }
            right?.let { rightValues.add(PointValue(index.toFloat(), it.toFloat())) }
        }

        val hasData = leftValues.isNotEmpty() || rightValues.isNotEmpty()
        mChart.visibility = if (hasData) View.VISIBLE else View.GONE
        mTvEmpty.visibility = if (hasData) View.GONE else View.VISIBLE
        if (!hasData) {
            return
        }

        val data = LineChartData()
        data.lines = listOf(
            buildLine(leftValues, LEFT_COLOR),
            buildLine(rightValues, RIGHT_COLOR),
        )

        val axisX = Axis().apply {
            textSize = 10
            maxLabelChars = 8
            setHasLines(true)
        }
        axisX.setValues(
            visible.mapIndexed { index, record ->
                AxisValue(index.toFloat(), formatDate(record.measuredAt).toCharArray())
            },
        )
        data.axisXBottom = axisX

        val axisY = Axis().apply {
            textSize = 10
            maxLabelChars = 6
            setHasLines(true)
        }
        data.axisYLeft = axisY

        mChart.lineChartData = data
        mChart.isInteractive = true

        val allValues = leftValues.map { it.y } + rightValues.map { it.y }
        val viewportMinY = if (mode == TrendMode.ACUITY) {
            0f
        } else {
            allValues.min().minus(0.5f)
        }
        val viewportMaxY = if (mode == TrendMode.ACUITY) {
            1.6f
        } else {
            allValues.max().plus(0.5f)
        }
        val maxX = (visible.size - 1).coerceAtLeast(1).toFloat()
        val viewport = Viewport(0f, viewportMinY, maxX, viewportMaxY)
        mChart.setViewportCalculationEnabled(false)
        mChart.maximumViewport = viewport
        mChart.currentViewport = viewport
    }

    private fun buildLine(values: List<PointValue>, color: Int): Line =
        Line(values).apply {
            this.color = color
            strokeWidth = 2
            pointRadius = 4
            pointColor = color
            setHasPoints(true)
            setHasLines(true)
        }

    private fun formatDate(raw: String): String =
        runCatching { dateFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)

    private companion object {
        const val LEFT_COLOR = 0xFF2E7D32.toInt()
        const val RIGHT_COLOR = 0xFF1976D2.toInt()
    }
}
