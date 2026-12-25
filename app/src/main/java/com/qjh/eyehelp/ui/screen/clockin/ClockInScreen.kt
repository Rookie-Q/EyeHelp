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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/** 打卡任务列表项，是否完成由当日打卡记录换算而来。 */
data class ClockInTaskItem(
    val remoteId: Long,
    val title: String,
    val description: String,
    val targetMinutes: Int,
    val clockedIn: Boolean,
)

/**
 * 护眼计划：任务打卡为主，自评作为安排任务时的可选参考。
 * [onBack] 为空时作为主标签页展示，否则展示返回按钮。
 */
@Composable
fun ClockInScreen(
    state: ClockInViewModel.UiState,
    onBack: (() -> Unit)?,
    onTaskClick: (ClockInTaskItem) -> Unit,
    onAddTask: () -> Unit,
    onOpenAssessment: () -> Unit,
    onMessageClick: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        if (onBack == null) {
            EyeHelpTopBar(
                title = stringResource(R.string.txt_eyeCarePlan),
                onMessageClick = onMessageClick,
            )
        } else {
            EyeHelpBackTopBar(
                title = stringResource(R.string.txt_eyeHelpClockIn),
                onBack = onBack,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            AssessmentCard(
                assessed = state.assessment?.assessed == true,
                level = state.assessment?.level,
                onOpenAssessment = onOpenAssessment,
            )
            SectionTitle(textRes = R.string.txt_myClockInTask)
            Column(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
            ) {
                if (state.loaded && state.tasks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.clockin_empty_tasks),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral500,
                    )
                }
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
}

@Composable
private fun AssessmentCard(
    assessed: Boolean,
    level: String?,
    onOpenAssessment: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.md,
            )
            .clickable(onClick = onOpenAssessment),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.cardPadding)) {
            Text(
                text = stringResource(R.string.clockin_assessment_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = if (assessed) {
                    stringResource(R.string.clockin_assessment_done, level.orEmpty())
                } else {
                    stringResource(R.string.clockin_assessment_empty)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = stringResource(
                    if (assessed) R.string.clockin_assessment_retry else R.string.clockin_assessment_action,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = Teal600,
            )
        }
    }
}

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
