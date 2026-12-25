package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.vision.VisionDataForm
import com.qjh.eyehelp.ui.screen.vision.WriteVisionDataScreen
import com.qjh.eyehelp.ui.screen.vision.WriteVisionDataViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 填写视力数据Activity：页面已迁移到 Compose（WriteVisionDataScreen），
 * 输入解析与结果提示在本类，校验与提交在 WriteVisionDataViewModel。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class WriteVisionDataActivity : BaseActivity() {

    private val viewModel: WriteVisionDataViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                WriteVisionDataScreen(
                    submitting = state.submitting,
                    onBack = ::finish,
                    onSubmit = { form -> submit(form) },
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
                        if (state.saved) {
                            viewModel.consumeSaved()
                            ToastUtils.showShortCenter(
                                this@WriteVisionDataActivity,
                                getString(R.string.txt_visionRecordSaved),
                            )
                            setResult(RESULT_OK)
                            finish()
                        }
                    }
                }
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@WriteVisionDataActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@WriteVisionDataActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }

    private fun submit(form: VisionDataForm) {
        viewModel.submit(
            visualAcuityLeft = toValueOrNull(form.visualAcuityLeft),
            visualAcuityRight = toValueOrNull(form.visualAcuityRight),
            correctedVisionLeft = toValueOrNull(form.correctedVisionLeft),
            correctedVisionRight = toValueOrNull(form.correctedVisionRight),
            axialLengthLeft = toValueOrNull(form.axialLengthLeft),
            axialLengthRight = toValueOrNull(form.axialLengthRight),
            intraocularPressureLeft = toValueOrNull(form.intraocularPressureLeft),
            intraocularPressureRight = toValueOrNull(form.intraocularPressureRight),
        )
    }

    /** 输入框文本转数值：留空或非法输入均视为未填写 */
    private fun toValueOrNull(text: String): Double? = text.trim().toDoubleOrNull()
}
