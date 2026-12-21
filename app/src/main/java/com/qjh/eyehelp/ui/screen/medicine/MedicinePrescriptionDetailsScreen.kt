package com.qjh.eyehelp.ui.screen.medicine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 中药配伍详情：主治功能、组成成分、用法用量三张描边卡片。
 * 只负责渲染，内容由 Activity 从 Intent 取出后传入。
 */
@Composable
fun MedicinePrescriptionDetailsScreen(
    title: String,
    function: String,
    component: String,
    usage: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = title,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            DetailSection(
                title = stringResource(R.string.txt_prescription_function),
                content = function,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
            DetailSection(
                title = stringResource(R.string.txt_prescription_component),
                content = component,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
            DetailSection(
                title = stringResource(R.string.txt_prescription_usage),
                content = usage,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}

/** 详情区块：品牌色描边卡片 + 竖条标题 + 下划线 + 正文 */
@Composable
private fun DetailSection(title: String, content: String) {
    val body = if (content.isBlank()) stringResource(R.string.txt_empty) else content
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.large,
        color = White,
        border = BorderStroke(2.dp, Teal600),
    ) {
        Column(modifier = Modifier.padding(vertical = EyeHelpSpacing.md)) {
            Row(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 18.dp)
                        .background(Teal600),
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Neutral900,
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.md),
                thickness = 2.dp,
                color = Teal500,
            )
            // 与旧版一致：正文首行缩进两个全角空格
            Text(
                text = "\u3000\u3000" + body,
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral700,
                modifier = Modifier.padding(
                    horizontal = EyeHelpSpacing.lg,
                    vertical = EyeHelpSpacing.md,
                ),
            )
        }
    }
}
