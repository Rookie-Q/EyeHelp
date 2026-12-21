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
import com.qjh.eyehelp.ui.screen.standard.VisionStandard2Screen
import com.qjh.eyehelp.ui.screen.standard.VisionStandard2ViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 儿童眼轴发育标准均值表Activity：页面已迁移到 Compose（VisionStandard2Screen），
 * 表格由 VisionStandard2ViewModel 按 code 加载，这里只处理错误提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class VisionStandard2Activity : BaseActivity() {

    private val viewModel: VisionStandard2ViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                VisionStandard2Screen(
                    ocularAxisTable = state.ocularAxis,
                    onBack = ::finish,
                )
            }
        }
        observeViewModel()
        viewModel.refresh() // 加载眼轴发育均值表
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@VisionStandard2Activity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
