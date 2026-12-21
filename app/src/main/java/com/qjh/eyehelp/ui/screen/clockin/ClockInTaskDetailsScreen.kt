package com.qjh.eyehelp.ui.screen.clockin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal600

/**
 * 打卡任务详情：任务图 + 名称 + 目标时长 + 说明 + 打卡按钮。
 * 只负责渲染与回调，当日打卡提交由 ClockInTaskDetailsViewModel 处理。
 */
@Composable
fun ClockInTaskDetailsScreen(
    title: String,
    description: String,
    targetMinutes: Int,
    clockedIn: Boolean,
    submitting: Boolean,
    onBack: () -> Unit,
    onClockIn: () -> Unit,
) {
    // 标题栏沿用任务名，缺失时回退到“护眼打卡”
    val barTitle = if (title.isEmpty()) stringResource(R.string.txt_eyeHelpClockIn) else title

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = barTitle,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            Image(
                painter = painterResource(R.drawable.bg_clock_in_task_1),
                contentDescription = stringResource(R.string.cd_clockInTaskImg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(EyeHelpShapes.large),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Teal600,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = pluralStringResource(
                    R.plurals.txt_clockInTask_targetMinutes,
                    targetMinutes,
                    targetMinutes,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            EyeHelpPrimaryButton(
                text = stringResource(
                    if (clockedIn) R.string.clockInTask_state_clockedIn else R.string.txt_clockIn,
                ),
                onClick = onClockIn,
                enabled = !clockedIn,
                loading = submitting,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}
