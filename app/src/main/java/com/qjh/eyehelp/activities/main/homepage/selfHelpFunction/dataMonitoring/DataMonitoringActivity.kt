package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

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
import com.qjh.eyehelp.ui.screen.vision.DataMonitoringScreen
import com.qjh.eyehelp.ui.screen.vision.DataMonitoringViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 数据监控Activity：页面已迁移到 Compose（DataMonitoringScreen），
 * 趋势数据由 DataMonitoringViewModel 提供，这里只处理错误提示与跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class DataMonitoringActivity : BaseActivity() {

    private val viewModel: DataMonitoringViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                DataMonitoringScreen(
                    state = state,
                    onBack = ::finish,
                    onModeChange = viewModel::setMode,
                    onPredictionClick = {
                        // 打开“近视预测”窗口
                        startActivity(Intent(this, MyopiaPredictionActivity::class.java))
                    },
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
                        ToastUtils.showShortCenter(this@DataMonitoringActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
