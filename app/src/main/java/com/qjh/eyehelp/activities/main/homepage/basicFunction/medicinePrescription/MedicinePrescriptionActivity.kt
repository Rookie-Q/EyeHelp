package com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription

import android.content.Intent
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
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.data.remote.PrescriptionDto
import com.qjh.eyehelp.ui.screen.medicine.MedicinePrescriptionScreen
import com.qjh.eyehelp.ui.screen.medicine.MedicinePrescriptionViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 中药配伍Activity：页面已迁移到 Compose（MedicinePrescriptionScreen），
 * 列表与自评提示在 MedicinePrescriptionViewModel，这里只处理跳转、提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MedicinePrescriptionActivity : BaseActivity() {

    private val viewModel: MedicinePrescriptionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                MedicinePrescriptionScreen(
                    state = state,
                    onBack = ::finish,
                    onPrescriptionClick = ::openDetails,
                    onPromptPositive = {
                        // 前往健康自评页面
                        startActivity(Intent(this, HealthSelfAssessmentActivity::class.java))
                        finish()
                    },
                    onPromptNegative = {
                        if (viewModel.state.value.prompt ==
                            MedicinePrescriptionViewModel.Prompt.REQUIRED
                        ) {
                            finish() // 未自评时关闭当前页面
                        } else {
                            viewModel.dismissPrompt() // 已有等级时留在本页
                        }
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
                        ToastUtils.showShortCenter(this@MedicinePrescriptionActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }

    /** 打开配方详情页面 */
    private fun openDetails(prescription: PrescriptionDto) {
        val intent = Intent(this, MedicinePrescriptionDetailsActivity::class.java).apply {
            putExtra("prescription_id", prescription.id)
            putExtra("prescription_name", prescription.name)
            putExtra("prescription_function", prescription.function)
            putExtra("prescription_component", prescription.component)
            putExtra("prescription_usage", buildUsage(prescription))
        }
        startActivity(intent)
    }

    /** 服务端的用量、适用人群与注意事项一并展示在“用法用量”区块。 */
    private fun buildUsage(prescription: PrescriptionDto): String {
        val details = mutableListOf(prescription.usage)
        prescription.dosage?.takeIf { it.isNotBlank() }?.let { details += it }
        prescription.fitPeople?.takeIf { it.isNotBlank() }
            ?.let { details += getString(R.string.txt_prescription_fitPeople, it) }
        prescription.note?.takeIf { it.isNotBlank() }
            ?.let { details += getString(R.string.txt_prescription_note, it) }
        return details.filter { it.isNotBlank() }.joinToString("；")
    }
}
