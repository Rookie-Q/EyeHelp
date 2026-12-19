package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionCenter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.WriteVisionDataActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.HistoricalVision
import com.qjh.eyehelp.bean.Vision
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.chart.MyLineChart
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.util.*
import kotlin.collections.ArrayList
import kotlinx.android.synthetic.main.activity_vision_center.*

/**
 * 视光中心
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
@Suppress("DEPRECATION")
class VisionCenterActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vision_center)

        // region titleView
        // 设置Title为“视光中心”
        titleView.setTitle(getString(R.string.title_visionCenter))
        // endregion

        loadBasicVisionData() // 加载用户基本数据

        // region spn_vision

        // endregion

        // region lineChart
        val rbVisualAcuity = findViewById<RadioButton>(R.id.rb_visualAcuity)
        rbVisualAcuity.performClick()
        // endregion

        // region tv_modifyVisionInfo
        tv_modifyVisionInfo.setOnClickListener {
            // 修改视力信息
            val intent = Intent(this, WriteVisionDataActivity::class.java)
            startActivityForResult(intent, 1)
        }
        // endregion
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            1 -> {
                val leftVisionDataList = data?.getStringArrayListExtra("leftVisionDataList")
                val rightVisionDataList = data?.getStringArrayListExtra("rightVisionDataList")
                leftVisionDataList?.apply {
                    val tvLeftList = listOf(
                        R.id.tv_visualAcuity_left,
                        R.id.tv_correctedVision_left,
                        R.id.tv_axialLength_left,
                        R.id.tv_intraocularPressure_left
                    )

                    val tvRightList = listOf(
                        R.id.tv_visualAcuity_right,
                        R.id.tv_correctedVision_right,
                        R.id.tv_axialLength_right,
                        R.id.tv_intraocularPressure_right
                    )

                    // 更新数据库
                    val myApplication = application as MyApplication
                    val userId = myApplication.getLoginUser().id
                    val dbHelper = MySQLiteOpenHelper(
                        this@VisionCenterActivity,
                        getString(R.string.app_database_name),
                        1
                    )
                    val db = dbHelper.writableDatabase

                    val currentTime = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val createTime: String = currentTime.format(formatter)

                    val vision = Vision(
                        -1,
                        userId,
                        leftVisionDataList[0].toFloat(),
                        rightVisionDataList!![0].toFloat(),
                        leftVisionDataList[1].toFloat(),
                        rightVisionDataList[1].toFloat(),
                        leftVisionDataList[2].toFloat(),
                        rightVisionDataList[2].toFloat(),
                        leftVisionDataList[3].toFloat(),
                        rightVisionDataList[3].toFloat(),
                        createTime
                    )
                    if (dbHelper.updateVision(db, vision)) {
                        for (i in leftVisionDataList.indices) {
                            val tvLeft = findViewById<TextView>(tvLeftList[i])
                            val tvRight = findViewById<TextView>(tvRightList[i])

                            tvLeft.text = leftVisionDataList[i]
                            tvRight.text = rightVisionDataList[i]
                        }
                        ToastUtils.showLongBottom(this@VisionCenterActivity, "修改成功!")
                    } else {
                        ToastUtils.showLongBottom(this@VisionCenterActivity, "修改失败")
                    }
                }
            }
        }
    }

    private fun showLineChart(position: Int) {
        val axisXLabel = getString(R.string.txt_axisXLabel_month)
        val axisXValues = ArrayList<String>()
        val nowMonth = Calendar.getInstance().get(Calendar.MONTH) + 1
        for (i in nowMonth..12) {
            axisXValues.add(i.toString())
        }
        for (i in 1 until nowMonth) {
            axisXValues.add(i.toString())
        }

        val myApplication = application as MyApplication
        val userId = myApplication.getLoginUser().id
        val dbHelper = MySQLiteOpenHelper(this, getString(R.string.app_database_name), 1)
        val db = dbHelper.writableDatabase
        val historicalVisionList = dbHelper.getHistoricalVisionList(db, userId)
        // 注意：historicalVisionList 可能为空，后续需加判断

        if (position == 0) {
            // 裸眼视力
            val axisYLabel = getString(R.string.txt_visualAcuity)
            val axisYValuesLeft = getHistoricalVision(historicalVisionList, 0)
            val axisYValuesRight = getHistoricalVision(historicalVisionList, 1)

            MyLineChart().init(
                lineChart,
                axisXLabel,
                axisXValues,
                axisYLabel,
                axisYValuesLeft,
                axisYValuesRight
            )
        } else if (position == 1) {
            // 眼轴长度
            val axisYLabel = getString(R.string.txt_axialLength)
            val axisYValuesLeft = getHistoricalVision(historicalVisionList, 2)
            val axisYValuesRight = getHistoricalVision(historicalVisionList, 3)

            MyLineChart().init(
                lineChart,
                axisXLabel,
                axisXValues,
                axisYLabel,
                axisYValuesLeft,
                axisYValuesRight
            )
        }
    }

    private fun loadBasicVisionData() {
        val myApplication = application as MyApplication
        val userId = myApplication.getLoginUser().id
        val dbHelper = MySQLiteOpenHelper(this, getString(R.string.app_database_name), 1)
        val db = dbHelper.writableDatabase
        val vision = dbHelper.getVision(db, userId)
        tv_visualAcuity_left.text = vision.visualAcuityLeft.toString()
        tv_visualAcuity_right.text = vision.visualAcuityRight.toString()
        tv_correctedVision_left.text = vision.correctedVisionLeft.toString()
        tv_correctedVision_right.text = vision.correctedVisionRight.toString()
        tv_axialLength_left.text = vision.axialLengthLeft.toString()
        tv_axialLength_right.text = vision.axialLengthRight.toString()
        tv_intraocularPressure_left.text = vision.intraocularPressureLeft.toString()
        tv_intraocularPressure_right.text = vision.intraocularPressureRight.toString()
    }

    /**
     * @param position 0 -> 裸眼视力(左), 1 -> 裸眼视力(右), 2 -> 眼轴长度(左), 3 -> 眼轴长度(右)
     */
    private fun getHistoricalVision(
        historicalVisionList: ArrayList<HistoricalVision>,
        position: Int
    ): ArrayList<Float> {
        val historicalVision = ArrayList<Float>()
        historicalVision.add(historicalVisionList[position].jan)
        historicalVision.add(historicalVisionList[position].feb)
        historicalVision.add(historicalVisionList[position].mar)
        historicalVision.add(historicalVisionList[position].apr)
        historicalVision.add(historicalVisionList[position].may)
        historicalVision.add(historicalVisionList[position].jun)
        historicalVision.add(historicalVisionList[position].jul)
        historicalVision.add(historicalVisionList[position].aug)
        historicalVision.add(historicalVisionList[position].sep)
        historicalVision.add(historicalVisionList[position].oct)
        historicalVision.add(historicalVisionList[position].nov)
        historicalVision.add(historicalVisionList[position].dec)
        return historicalVision
    }
}
