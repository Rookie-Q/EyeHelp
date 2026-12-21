package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.standard.VisionStandardScreen
import com.qjh.eyehelp.ui.screen.standard.VisionStandardViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 视力标准Activity：页面已迁移到 Compose（VisionStandardScreen），
 * 标准参考文本由 VisionStandardViewModel 提供，这里只处理提示与跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class VisionStandardActivity : BaseActivity() {

    private val viewModel: VisionStandardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                VisionStandardScreen(
                    standards = state.standards,
                    onBack = ::finish,
                    onVisionDevelopmentClick = {
                        // 学龄前婴幼儿视力发育标准
                        startActivity(Intent(this, VisionStandard1Activity::class.java))
                    },
                    onOcularAxisClick = {
                        // 儿童眼轴发育标准均值表
                        startActivity(Intent(this, VisionStandard2Activity::class.java))
                    },
                )
            }
        }
        observeViewModel()
        viewModel.refresh() // 加载服务端维护的标准参考文本
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@VisionStandardActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
