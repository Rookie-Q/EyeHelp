package com.qjh.eyehelp.ui.screen.clockin

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/**
 * 打卡任务列表项：只保留界面展示与跳转详情所需的信息，
 * 是否已打卡由当日打卡记录换算而来。
 */
data class ClockInTaskItem(
    val remoteId: Long,
    val title: String,
    val description: String,
    val targetMinutes: Int,
    val clockedIn: Boolean,
)

/**
 * 护眼打卡：标题栏 + “我的打卡任务”列表 + 新增任务入口，
 * 进入页面时按最近一次自评结果弹出引导弹窗。
 * 只负责渲染与回调，任务与自评状态来自 ClockInViewModel。
 */
@Composable
fun ClockInScreen(
    state: ClockInViewModel.UiState,
    onBack: () -> Unit,
    onTaskClick: (ClockInTaskItem) -> Unit,
    onAddTask: () -> Unit,
    onOpenAssessment: () -> Unit,
    onExit: () -> Unit,
) {
    // 自评引导弹窗只在任务加载完成后展示一次，与旧版一致
    var guideShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state.loaded) {
        if (state.loaded) {
            guideShown = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_eyeHelpClockIn),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionTitle(textRes = R.string.txt_myClockInTask)
            Column(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
            ) {
                state.tasks.forEach { task ->
                    val item = ClockInTaskItem(
                        remoteId = task.id,
                        title = task.title,
                        description = task.description.orEmpty(),
                        targetMinutes = task.targetMinutes,
                        clockedIn = task.id in state.completedTaskIds,
                    )
                    TaskCard(item = item, onClick = { onTaskClick(item) })
                }
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_addClockInTask),
                    onClick = onAddTask,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            }
        }
    }

    if (guideShown) {
        AssessmentGuideDialog(
            assessed = state.assessment?.assessed == true,
            level = state.assessment?.level.orEmpty(),
            onOpenAssessment = onOpenAssessment,
            onStay = { guideShown = false },
            onExit = {
                guideShown = false
                onExit()
            },
        )
    }
}

/** 区块标题：与其它已迁移页面的小节标题保持一致 */
@Composable
private fun SectionTitle(@StringRes textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Neutral900,
        modifier = Modifier.padding(
            horizontal = EyeHelpSpacing.screenHorizontal,
            vertical = EyeHelpSpacing.md,
        ),
    )
}

/** 单个打卡任务卡片：任务名 + 今日状态 + 简介 */
@Composable
private fun TaskCard(item: ClockInTaskItem, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(20.dp)
                        .background(Teal500, CircleShape),
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                Text(
                    text = stringResource(
                        if (item.clockedIn) {
                            R.string.clockInTask_state_clockedIn
                        } else {
                            R.string.clockInTask_state_notClockedIn
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.clockedIn) Blue500 else Red500,
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            HorizontalDivider(thickness = 1.dp, color = Neutral100)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * 自评引导弹窗：已自评时询问是否修改等级，未自评时提示先完成自评。
 * 两个分支都不可取消，与旧版 setCancelable(false) 一致。
 */
@Composable
private fun AssessmentGuideDialog(
    assessed: Boolean,
    level: String,
    onOpenAssessment: () -> Unit,
    onStay: () -> Unit,
    onExit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = stringResource(R.string.txt_tips)) },
        text = {
            Text(
                text = if (assessed) {
                    stringResource(R.string.msg_visionLevelConfirm, level)
                } else {
                    stringResource(R.string.msg_assessmentRequired)
                },
            )
        },
        confirmButton = {
            TextButton(onClick = onOpenAssessment) {
                Text(
                    text = stringResource(
                        if (assessed) R.string.txt_yes else R.string.txt_ok,
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = if (assessed) onStay else onExit) {
                Text(
                    text = stringResource(
                        if (assessed) R.string.txt_no else R.string.txt_close,
                    ),
                )
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}
