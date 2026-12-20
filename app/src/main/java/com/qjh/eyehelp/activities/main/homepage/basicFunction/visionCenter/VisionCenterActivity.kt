package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionCenter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.WriteVisionDataActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.databinding.ActivityVisionCenterBinding
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.chart.MyLineChart
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.ZoneId
import kotlin.collections.ArrayList

/**
 * 视光中心
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionCenterActivity : BaseActivity() {

    private lateinit var binding: ActivityVisionCenterBinding
    private val visionRecordRepository = VisionRecordRepository()
    private var records: List<VisionRecordDto> = emptyList()
    private var currentChartPosition = 0 // 0 -> 裸眼视力，1 -> 眼轴长度

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVisionCenterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // region titleView
        // 设置Title为“视光中心”
        binding.titleView.setTitle(getString(R.string.title_visionCenter))
        // endregion

        // region lineChart
        val rbVisualAcuity = findViewById<RadioButton>(R.id.rb_visualAcuity)
        rbVisualAcuity.performClick()
        // endregion

        // region tv_modifyVisionInfo
        binding.tvModifyVisionInfo.setOnClickListener {
            // 修改视力信息
            val intent = Intent(this, WriteVisionDataActivity::class.java)
            startActivity(intent)
        }
        // endregion
    }

    override fun onResume() {
        super.onResume()
        // 返回本页时重新拉取，保证刚提交的视力记录立即生效
        loadVisionRecords()
    }

    // region radioButton
    fun onRadioButtonClicked(view: View) {
        if (view is RadioButton) {
            val checked = view.isChecked
            when (view.getId()) {
                R.id.rb_visualAcuity ->
                    if (checked) {
                        showLineChart(0)
                    }
                R.id.rb_axialLength ->
                    if (checked) {
                        showLineChart(1)
                    }
            }
        }
    }
    // endregion

    /**
     * 最近一条视力记录对应“基本视力信息”
     */
    private fun loadVisionRecords() {
        lifecycleScope.launch {
            try {
                records = visionRecordRepository.listAll()
                renderLatestRecord(records.firstOrNull())
                showLineChart(currentChartPosition)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@VisionCenterActivity,
                    e.message ?: getString(R.string.txt_basicVisionInfo)
                )
            }
        }
    }

    private fun renderLatestRecord(record: VisionRecordDto?) {
        binding.tvVisualAcuityLeft.text = formatValue(record?.visualAcuityLeft)
        binding.tvVisualAcuityRight.text = formatValue(record?.visualAcuityRight)
        binding.tvCorrectedVisionLeft.text = formatValue(record?.correctedVisionLeft)
        binding.tvCorrectedVisionRight.text = formatValue(record?.correctedVisionRight)
        binding.tvAxialLengthLeft.text = formatValue(record?.axialLengthLeft)
        binding.tvAxialLengthRight.text = formatValue(record?.axialLengthRight)
        binding.tvIntraocularPressureLeft.text = formatValue(record?.intraocularPressureLeft)
        binding.tvIntraocularPressureRight.text = formatValue(record?.intraocularPressureRight)
    }

    private fun formatValue(value: Double?): String =
        value?.toString() ?: getString(R.string.txt_empty)

    /**
     * 以服务端视力记录按自然月聚合，取每月最新一条绘制近 12 个月趋势。
     */
    private fun showLineChart(position: Int) {
        currentChartPosition = position
        if (records.isEmpty()) {
            return
        }

        val now = YearMonth.now()
        val months = (11 downTo 0).map { now.minusMonths(it.toLong()) }
        val axisXValues = ArrayList(months.map { it.monthValue.toString() })
        val latestByMonth = LinkedHashMap<YearMonth, VisionRecordDto>()
        records.forEach { record ->
            val month = monthOf(record.measuredAt) ?: return@forEach
            if (!latestByMonth.containsKey(month)) {
                latestByMonth[month] = record
            }
        }

        val axisYLabel: String
        val axisYValuesLeft = ArrayList<Float>()
        val axisYValuesRight = ArrayList<Float>()
        if (position == 0) {
            // 裸眼视力
            axisYLabel = getString(R.string.txt_visualAcuity)
            months.forEach { month ->
                val record = latestByMonth[month]
                axisYValuesLeft.add(record?.visualAcuityLeft?.toFloat() ?: 0f)
                axisYValuesRight.add(record?.visualAcuityRight?.toFloat() ?: 0f)
            }
        } else {
            // 眼轴长度
            axisYLabel = getString(R.string.txt_axialLength)
            months.forEach { month ->
                val record = latestByMonth[month]
                axisYValuesLeft.add(record?.axialLengthLeft?.toFloat() ?: 0f)
                axisYValuesRight.add(record?.axialLengthRight?.toFloat() ?: 0f)
            }
        }

        MyLineChart().init(
            binding.lineChart,
            getString(R.string.txt_axisXLabel_month),
            axisXValues,
            axisYLabel,
            axisYValuesLeft,
            axisYValuesRight
        )
    }

    private fun monthOf(measuredAt: String): YearMonth? {
        val instant = runCatching { Instant.parse(measuredAt) }
            .getOrElse { runCatching { OffsetDateTime.parse(measuredAt).toInstant() }.getOrNull() }
            ?: return null
        return YearMonth.from(instant.atZone(ZoneId.systemDefault()))
    }
}
