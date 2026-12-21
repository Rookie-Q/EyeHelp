package com.qjh.eyehelp.activities.main.visionRecords

import android.os.Bundle
import androidx.activity.compose.setContent
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.visionrecords.EyeHealthDevelopmentRecordsScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme

/**
 * 眼健康发育档案Activity：页面已迁移到 Compose（EyeHealthDevelopmentRecordsScreen），
 * 内容为静态示意图，本类只负责挂载 Compose 与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class EyeHealthDevelopmentRecordsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                EyeHealthDevelopmentRecordsScreen(onBack = ::finish)
            }
        }
    }
}
