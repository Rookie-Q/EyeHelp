package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.White

/**
 * 眼屈光干预档案：温馨提示 + 档案模板示意图（卡片内按比例展示并附图注）。
 * 页面为静态内容，无网络数据。
 */
@Composable
fun RefractiveInterventionRecordsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_refractiveInterventionRecords),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            VisionRecordTips(descriptionLines = VisionRecordDescriptions.REFRACTIVE)
            VisionRecordTemplateCard(
                images = listOf(
                    R.drawable.bg_refractive_intervention_1,
                    R.drawable.bg_refractive_intervention_2,
                ),
            )
        }
    }
}

/**
 * 档案模板卡：把示意图收进白卡片，按比例缩放而不是固定高度拉伸，
 * 底部补一句图注说明模板与真实数据的关系。
 */
@Composable
internal fun VisionRecordTemplateCard(images: List<Int>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(EyeHelpSpacing.md),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.md)) {
            images.forEachIndexed { index, res ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                }
                Image(
                    painter = painterResource(res),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = stringResource(R.string.visionRecords_template_note),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
            )
        }
    }
}
