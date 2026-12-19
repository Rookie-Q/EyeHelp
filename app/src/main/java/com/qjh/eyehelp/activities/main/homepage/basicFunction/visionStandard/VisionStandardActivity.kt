package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.content.Intent
import android.os.Bundle
import com.csdn.roundview.RoundRelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.view.TitleBackView

/**
 * 视力标准Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionStandardActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mBtnStandard1: RoundRelativeLayout
    private lateinit var mBtnStandard2: RoundRelativeLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vision_standard)

        // mTbv
        mTbv = findViewById(R.id.tbv_visionStandard)
        mTbv.setTitle(getString(R.string.txt_visionStandard)) // 设置标题为“视力标准”

        // mBtnStandard1
        mBtnStandard1 = findViewById(R.id.btn_visionDevelopmentStandard)
        mBtnStandard1.setOnClickListener {
            val intent = Intent(this, VisionStandard1Activity::class.java)
            startActivity(intent) // 打开VisionStandard1Activity
        }

        // mBtnStandard2
        mBtnStandard2 = findViewById(R.id.btn_ocularAxisDevelopmentStandard)
        mBtnStandard2.setOnClickListener {
            val intent = Intent(this, VisionStandard2Activity::class.java)
            startActivity(intent) // 打开VisionStandard2Activity
        }
    }
}