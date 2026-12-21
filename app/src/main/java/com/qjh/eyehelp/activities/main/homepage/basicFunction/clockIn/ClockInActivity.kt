package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.ui.screen.clockin.ClockInScreen
import com.qjh.eyehelp.ui.screen.clockin.ClockInTaskItem
import com.qjh.eyehelp.ui.screen.clockin.ClockInViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 护眼打卡Activity：页面已迁移到 Compose（ClockInScreen），
 * 任务与当日状态来自 ClockInViewModel，本类负责跳转、自评引导与错误提示。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class ClockInActivity : BaseActivity() {

    private val viewModel: ClockInViewModel by viewModels()

    private val addTaskLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.refreshTasks()
            }
        }

    private val showTaskLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.refreshTasks()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                ClockInScreen(
                    state = state,
                    onBack = ::finish,
                    onTaskClick = ::openTaskDetails,
                    onAddTask = {
                        val intent = Intent(this, AddClockInTaskActivity::class.java)
                        addTaskLauncher.launch(intent)
                    },
                    onOpenAssessment = ::openAssessment,
                    onExit = ::finish,
                )
            }
        }
        observeViewModel()
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@ClockInActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }

    /** 跳转任务详情：任务 id 无效（本地推荐任务）时不跳转，与旧版一致。 */
    private fun openTaskDetails(task: ClockInTaskItem) {
        if (task.remoteId <= 0L) {
            return
        }
        val intent = Intent(this, ClockInTaskDetailsActivity::class.java)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_ID, task.remoteId)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_TITLE, task.title)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_DESCRIPTION, task.description)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TARGET_MINUTES, task.targetMinutes)
        intent.putExtra(
            ClockInTaskDetailsActivity.EXTRA_TASK_STATE,
            getString(
                if (task.clockedIn) {
                    R.string.clockInTask_state_clockedIn
                } else {
                    R.string.clockInTask_state_notClockedIn
                },
            ),
        )
        showTaskLauncher.launch(intent)
    }

    /** 自评引导的确认分支：进入健康自评并结束当前页面。 */
    private fun openAssessment() {
        val intent = Intent(this, HealthSelfAssessmentActivity::class.java)
        startActivity(intent)
        finish()
    }
}
