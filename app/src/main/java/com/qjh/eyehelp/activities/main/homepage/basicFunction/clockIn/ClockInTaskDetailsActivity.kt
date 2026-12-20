package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ClockInRecordCreateBody
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 打卡任务详情与打卡Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ClockInTaskDetailsActivity : BaseActivity() {

    companion object {
        const val EXTRA_TASK_ID = "taskId"
        const val EXTRA_TASK_TITLE = "taskTitle"
        const val EXTRA_TASK_DESCRIPTION = "taskDescription"
        const val EXTRA_TARGET_MINUTES = "targetMinutes"
        const val EXTRA_TASK_STATE = "taskState"
    }

    private lateinit var mTbv: TitleBackView
    private lateinit var mBtnClockIn: Button
    private lateinit var mTvTitle: TextView
    private lateinit var mTvDuration: TextView
    private lateinit var mTvDescription: TextView
    private val clockInRepository = ClockInRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clock_in_task_details)

        // mTbv
        mTbv = findViewById(R.id.tbv_clockInTaskDetails)

        mTvTitle = findViewById(R.id.tv_clockInTaskDetails_title)
        mTvDuration = findViewById(R.id.tv_clockInTaskDetails_duration)
        mTvDescription = findViewById(R.id.tv_clockInTaskDetails_description)
        mBtnClockIn = findViewById(R.id.btn_clockIn)

        val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE).orEmpty()
        val targetMinutes = intent.getIntExtra(EXTRA_TARGET_MINUTES, 10)
        val taskState = intent.getStringExtra(EXTRA_TASK_STATE).orEmpty()

        mTbv.setTitle(taskTitle.ifEmpty { getString(R.string.txt_eyeHelpClockIn) })
        mTvTitle.text = taskTitle
        mTvDuration.text = getString(R.string.txt_clockInTask_targetMinutes, targetMinutes)
        mTvDescription.text = intent.getStringExtra(EXTRA_TASK_DESCRIPTION).orEmpty()

        if (taskState == getString(R.string.clockInTask_state_clockedIn)) {
            // 今日已完成，避免重复打卡
            mBtnClockIn.text = getString(R.string.clockInTask_state_clockedIn)
            mBtnClockIn.isEnabled = false
        } else {
            mBtnClockIn.setOnClickListener { clockIn(targetMinutes) }
        }
    }

    private fun clockIn(targetMinutes: Int) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        if (taskId <= 0L) {
            return
        }
        mBtnClockIn.isEnabled = false
        lifecycleScope.launch {
            try {
                clockInRepository.clockIn(
                    taskId,
                    ClockInRecordCreateBody(durationMinutes = targetMinutes),
                )
                ToastUtils.showShortCenter(
                    this@ClockInTaskDetailsActivity,
                    getString(R.string.txt_clockIn_successfully)
                )
                setResult(Activity.RESULT_OK)
                finish()
            } catch (e: ApiException) {
                mBtnClockIn.isEnabled = true
                ToastUtils.showShortCenter(
                    this@ClockInTaskDetailsActivity,
                    e.message ?: getString(R.string.txt_clockIn_successfully)
                )
            }
        }
    }
}
