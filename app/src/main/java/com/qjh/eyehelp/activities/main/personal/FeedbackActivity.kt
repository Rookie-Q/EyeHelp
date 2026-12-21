package com.qjh.eyehelp.activities.main.personal

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.feedback.FeedbackScreen
import com.qjh.eyehelp.ui.screen.feedback.FeedbackViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 意见反馈Activity：页面已迁移到 Compose（FeedbackScreen），
 * 类型切换、内容校验、提交与历史记录在 FeedbackViewModel，这里只处理提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class FeedbackActivity : BaseActivity() {

    private val viewModel: FeedbackViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                FeedbackScreen(
                    state = state,
                    onBack = ::finish,
                    onTypeChange = viewModel::setType,
                    onContentChange = viewModel::setContent,
                    onSubmit = viewModel::submit,
                    onSubmittedConfirm = {
                        viewModel.consumeSubmitted()
                        finish()
                    },
                )
            }
        }
        observeViewModel()
        viewModel.refreshHistory()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@FeedbackActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@FeedbackActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
