package com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription

import android.os.Bundle
import androidx.activity.compose.setContent
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.medicine.MedicinePrescriptionDetailsScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme

/**
 * 中药配伍详情Activity：页面已迁移到 Compose（MedicinePrescriptionDetailsScreen），
 * 配伍内容沿用旧版 Intent extra，本类只负责取出内容并渲染。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MedicinePrescriptionDetailsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = intent.getStringExtra("prescription_name")
            ?: getString(R.string.txt_prescriptionName)
        val function = intent.getStringExtra("prescription_function").orEmpty()
        val component = intent.getStringExtra("prescription_component").orEmpty()
        val usage = intent.getStringExtra("prescription_usage").orEmpty()

        setContent {
            EyeHelpTheme {
                MedicinePrescriptionDetailsScreen(
                    title = title,
                    function = function,
                    component = component,
                    usage = usage,
                    onBack = ::finish,
                )
            }
        }
    }
}
