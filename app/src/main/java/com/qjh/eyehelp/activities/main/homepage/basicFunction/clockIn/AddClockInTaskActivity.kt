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
import com.qjh.eyehelp.ui.screen.clockin.AddClockInTaskScreen
import com.qjh.eyehelp.ui.screen.clockin.AddClockInTaskViewModel
import com.qjh.eyehelp.ui.screen.clockin.ClockInTaskDraft
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 添加打卡任务Activity：页面已迁移到 Compose（AddClockInTaskScreen），
 * 推荐任务文案在本类，过滤与写入服务端在 AddClockInTaskViewModel。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class AddClockInTaskActivity : BaseActivity() {

    private val viewModel: AddClockInTaskViewModel by viewModels()

    /** 添加成功只处理一次，避免状态重放重复弹提示。 */
    private var addedHandled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val presets = presetTasks()

        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                AddClockInTaskScreen(
                    state = state,
                    presets = presets,
                    onBack = ::finish,
                    onAddSelected = viewModel::addSelected,
                )
                LaunchedEffect(state.added) {
                    if (state.added && !addedHandled) {
                        addedHandled = true
                        ToastUtils.showShortCenter(
                            this@AddClockInTaskActivity,
                            getString(R.string.txt_add_successfully),
                        )
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                }
            }
        }
        observeViewModel()
        viewModel.loadAvailable(presets.map { it.name })
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@AddClockInTaskActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@AddClockInTaskActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }

    /**
     * 推荐任务与旧版本保持一致，目标时长写入服务端。
     */
    private fun presetTasks(): List<ClockInTaskDraft> =
        listOf(
            preset(R.string.clockInTask_name1, R.string.clockInTask_abstract1, 10),
            preset(R.string.clockInTask_name2, R.string.clockInTask_abstract2, 10),
            preset(R.string.clockInTask_name3, R.string.clockInTask_abstract3, 10),
            preset(R.string.clockInTask_name4, R.string.clockInTask_abstract4, 10),
            preset(R.string.clockInTask_name5, R.string.clockInTask_abstract5, 5),
        )

    private fun preset(nameRes: Int, descriptionRes: Int, targetMinutes: Int): ClockInTaskDraft =
        ClockInTaskDraft(
            name = getString(nameRes),
            description = getString(descriptionRes),
            targetMinutes = targetMinutes,
        )
}
