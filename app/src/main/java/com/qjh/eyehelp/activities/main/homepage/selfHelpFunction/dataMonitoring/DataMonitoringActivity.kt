package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.content.Intent
import android.os.Bundle
import com.csdn.roundview.RoundRelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.view.TitleBackView

/**
 * 数据监控Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class DataMonitoringActivity : BaseActivity() {

    private lateinit var mTbvDataMonitoring: TitleBackView
    private lateinit var mBtnMyopiaPrediction: RoundRelativeLayout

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
    }
}