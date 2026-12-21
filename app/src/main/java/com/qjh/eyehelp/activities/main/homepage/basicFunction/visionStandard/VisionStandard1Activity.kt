package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.standard.VisionStandard1Screen
import com.qjh.eyehelp.ui.screen.standard.VisionStandard1ViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 学龄前婴幼儿视力发育标准Activity：页面已迁移到 Compose（VisionStandard1Screen），
 * 两张表格由 VisionStandard1ViewModel 按 code 加载，这里只处理错误提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class VisionStandard1Activity : BaseActivity() {

    private val viewModel: VisionStandard1ViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                VisionStandard1Screen(
                    visionDevelopmentTable = state.visionDevelopment,
                    physiologicalDiopterTable = state.physiologicalDiopter,
                    onBack = ::finish,
                )
            }
        }
        observeViewModel()
        viewModel.refresh() // 加载两张标准表格
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@VisionStandard1Activity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
