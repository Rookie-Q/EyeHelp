package com.qjh.eyehelp.activities.main.visionRecords

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.vision.VisionRecordsViewModel
import com.qjh.eyehelp.ui.screen.visionrecords.VisionHealthRecordsScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 视力健康档案Activity：页面已迁移到 Compose（VisionHealthRecordsScreen），
 * 记录拉取与空态由 VisionRecordsViewModel 处理，本类只负责提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class VisionHealthRecordsActivity : BaseActivity() {

    private val viewModel: VisionRecordsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                VisionHealthRecordsScreen(
                    state = state,
                    onBack = ::finish,
                )
            }
        }
        observeViewModel()
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@VisionHealthRecordsActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
