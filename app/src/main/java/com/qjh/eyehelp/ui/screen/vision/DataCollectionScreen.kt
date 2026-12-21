package com.qjh.eyehelp.ui.screen.vision

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.LeafGreen
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.SkyDeep
import com.qjh.eyehelp.ui.theme.White

/**
 * 线下数据采集：两个彩色入口卡片（填写视力数据 / 线下数据采集预约）。
 * 纯渲染，跳转由 DataCollectionActivity 处理。
 */
@Composable
fun DataCollectionScreen(
    onBack: () -> Unit,
    onWriteVisionData: () -> Unit,
    onOfflineDataCollection: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_dataCollection),
            onBack = onBack,
        )
        Column(
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.xxxl,
            ),
        ) {
            EntryCard(
                iconRes = R.drawable.bg_write,
                titleRes = R.string.txt_writeVisionData,
                color = LeafGreen,
                onClick = onWriteVisionData,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
            EntryCard(
                iconRes = R.drawable.bg_offline_appointment,
                titleRes = R.string.txt_offlineDataCollection,
                color = SkyDeep,
                onClick = onOfflineDataCollection,
            )
        }
    }
}

/** 采集入口卡：纯色底 + 左侧图标 + 白色标题 */
@Composable
private fun EntryCard(
    @DrawableRes iconRes: Int,
    @StringRes titleRes: Int,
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = White,
            )
        }
    }
}
