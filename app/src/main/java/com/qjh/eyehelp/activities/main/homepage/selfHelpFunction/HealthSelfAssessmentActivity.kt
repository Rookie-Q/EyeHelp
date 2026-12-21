package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.assessment.HealthSelfAssessmentScreen
import com.qjh.eyehelp.ui.screen.assessment.HealthSelfAssessmentViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 健康自评Activity：页面已迁移到 Compose（HealthSelfAssessmentScreen），
 * 作答交互在 Screen 内部，计分与提交在 HealthSelfAssessmentViewModel，本类负责错误提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class HealthSelfAssessmentActivity : BaseActivity() {

    private val viewModel: HealthSelfAssessmentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                HealthSelfAssessmentScreen(
                    submitting = state.submitting,
                    result = state.result,
                    onBack = ::finish,
                    onSubmit = viewModel::submit,
                    onConsumeResult = viewModel::consumeResult,
                    onClose = ::finish,
                )
            }
        }
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@HealthSelfAssessmentActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
