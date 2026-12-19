package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView

class ClockInTaskDetailsActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mBtnClockIn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clock_in_task_details)

        // mTbv
        mTbv = findViewById(R.id.tbv_clockInTaskDetails)
        mTbv.setTitle(getString(R.string.clockInTask_name1)) // 设置标题为“揉拍疗法”

        // mBtnClockIn
        mBtnClockIn = findViewById(R.id.btn_clockIn)
        val taskOption = intent.getIntExtra(MyApplication.TASK_OPTION, MyApplication.SHOW_TASK)
        if (taskOption == MyApplication.ADD_TASK) {
            mBtnClockIn.visibility = View.GONE // 隐藏打卡按钮
        } else if (taskOption == MyApplication.SHOW_TASK) {
            // 打卡
            mBtnClockIn.setOnClickListener {
                ToastUtils.showShortCenter(this, getString(R.string.txt_clockIn_successfully))
                intent.putExtra(MyApplication.CLOCK_IN_STATE, MyApplication.OK)
                setResult(Activity.RESULT_OK, intent)
                finish()
            }
        }
    }
}