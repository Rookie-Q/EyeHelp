package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionCenter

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
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.WriteVisionDataActivity
import com.qjh.eyehelp.ui.screen.vision.VisionCenterScreen
import com.qjh.eyehelp.ui.screen.vision.VisionCenterViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 视光中心Activity：页面已迁移到 Compose（VisionCenterScreen），
 * 最近一次视力信息与趋势聚合在 VisionCenterViewModel，这里只处理错误提示与跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class VisionCenterActivity : BaseActivity() {

    private val viewModel: VisionCenterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                VisionCenterScreen(
                    state = state,
                    onBack = ::finish,
                    onMetricChange = viewModel::setMetric,
                    onModifyClick = {
                        // 修改视力信息
                        startActivity(Intent(this, WriteVisionDataActivity::class.java))
                    },
                )
            }
        }
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        // 返回本页时重新拉取，保证刚提交的视力记录立即生效
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@VisionCenterActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
