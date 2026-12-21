package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.clockin.ClockInTaskDetailsScreen
import com.qjh.eyehelp.ui.screen.clockin.ClockInTaskDetailsViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 打卡任务详情与打卡Activity：页面已迁移到 Compose（ClockInTaskDetailsScreen），
 * 打卡提交在 ClockInTaskDetailsViewModel，本类负责提示与结果回传。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class ClockInTaskDetailsActivity : BaseActivity() {

    companion object {
        const val EXTRA_TASK_ID = "taskId"
        const val EXTRA_TASK_TITLE = "taskTitle"
        const val EXTRA_TASK_DESCRIPTION = "taskDescription"
        const val EXTRA_TARGET_MINUTES = "targetMinutes"
        const val EXTRA_TASK_STATE = "taskState"
    }

    private val viewModel: ClockInTaskDetailsViewModel by viewModels()

    /** 打卡成功只处理一次，避免状态重放重复提示。 */
    private var clockInHandled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val taskTitle = intent.getStringExtra(EXTRA_TASK_TITLE).orEmpty()
        val taskDescription = intent.getStringExtra(EXTRA_TASK_DESCRIPTION).orEmpty()
        val targetMinutes = intent.getIntExtra(EXTRA_TARGET_MINUTES, 10)
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val clockedInToday =
            intent.getStringExtra(EXTRA_TASK_STATE) == getString(R.string.clockInTask_state_clockedIn)

        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                ClockInTaskDetailsScreen(
                    title = taskTitle,
                    description = taskDescription,
                    targetMinutes = targetMinutes,
                    clockedIn = clockedInToday || state.clockedIn,
                    submitting = state.submitting,
                    onBack = ::finish,
                    onClockIn = { viewModel.clockIn(taskId, targetMinutes) },
                )
                LaunchedEffect(state.clockedIn) {
                    if (state.clockedIn && !clockInHandled) {
                        clockInHandled = true
                        ToastUtils.showShortCenter(
                            this@ClockInTaskDetailsActivity,
                            getString(R.string.txt_clockIn_successfully),
                        )
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                }
            }
        }
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@ClockInTaskDetailsActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
