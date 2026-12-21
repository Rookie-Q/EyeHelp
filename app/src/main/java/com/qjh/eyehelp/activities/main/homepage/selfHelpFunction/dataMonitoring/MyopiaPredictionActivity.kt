package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.prediction.MyopiaPredictionScreen
import com.qjh.eyehelp.ui.screen.prediction.MyopiaPredictionViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 近视预测Activity：页面已迁移到 Compose（MyopiaPredictionScreen），
 * 条件采集在界面本地，预测请求与结果在 MyopiaPredictionViewModel。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MyopiaPredictionActivity : BaseActivity() {

    private val viewModel: MyopiaPredictionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                MyopiaPredictionScreen(
                    predicting = state.predicting,
                    onBack = ::finish,
                    onForecast = { selection ->
                        // 预测由服务端计算，图表曲线与结论文案均来自接口
                        viewModel.predict(
                            initialAge = selection.initialAge,
                            initialDegree = selection.initialDegree,
                            intervention = selection.intervention,
                            habitLevel = selection.habitLevel,
                        )
                    },
                )
            }
        }
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        state.prediction?.let { prediction ->
                            viewModel.consumePrediction()
                            startActivity(
                                MyopiaPredictionResultActivity.createIntent(
                                    this@MyopiaPredictionActivity,
                                    prediction,
                                ),
                            )
                        }
                    }
                }
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@MyopiaPredictionActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
