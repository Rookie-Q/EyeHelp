package com.qjh.eyehelp.ui.screen.standard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionStandardDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Green500
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 视力标准：两条发育标准入口 + 服务端维护的标准参考文本。
 * 只负责渲染，标准文本由 VisionStandardViewModel 提供。
 */
@Composable
fun VisionStandardScreen(
    standards: List<VisionStandardDto>,
    onBack: () -> Unit,
    onVisionDevelopmentClick: () -> Unit,
    onOcularAxisClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_visionStandard),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            StandardEntryCard(
                iconRes = R.drawable.bg_vision_standard_1,
                title = stringResource(R.string.txt_visionDevelopmentStandard),
                color = Blue500,
                onClick = onVisionDevelopmentClick,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            StandardEntryCard(
                iconRes = R.drawable.bg_vision_standard_2,
                title = stringResource(R.string.txt_ocularAxisDevelopmentStandard),
                color = Green500,
                onClick = onOcularAxisClick,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
            Text(
                text = stringResource(R.string.txt_standardsReference),
                style = MaterialTheme.typography.titleLarge,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Column(verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md)) {
                standards.forEach { standard ->
                    StandardReference(standard = standard)
                }
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}

/** 发育标准入口大卡片：纯色底 + 图标 + 白色标题 */
@Composable
private fun StandardEntryCard(
    iconRes: Int,
    title: String,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.large,
        color = color,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EyeHelpSpacing.xl),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = title,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = White,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 单条标准参考：类型 · 标题 + 正文 */
@Composable
private fun StandardReference(standard: VisionStandardDto) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (standard.type.isBlank()) {
                standard.title
            } else {
                "${standard.type} · ${standard.title}"
            },
            style = MaterialTheme.typography.titleMedium,
            color = Teal600,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xxs))
        Text(
            text = standard.content,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral700,
        )
    }
}
