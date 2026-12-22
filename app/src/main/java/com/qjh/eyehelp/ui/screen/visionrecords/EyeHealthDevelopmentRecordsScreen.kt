package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.Neutral50

/**
 * 眼健康发育档案：温馨提示 + 档案模板示意图（卡片内按比例展示并附图注）。
 * 页面为静态内容，无网络数据。
 */
@Composable
fun EyeHealthDevelopmentRecordsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_eyeHealthDevelopmentRecords),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            VisionRecordTips(descriptionLines = VisionRecordDescriptions.DEVELOPMENT)
            VisionRecordTemplateCard(images = listOf(R.drawable.bg_eye_health_development))
        }
    }
}
