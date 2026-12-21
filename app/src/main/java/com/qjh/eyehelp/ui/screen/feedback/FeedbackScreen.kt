package com.qjh.eyehelp.ui.screen.feedback

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.Amber100
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Green100
import com.qjh.eyehelp.ui.theme.Green500
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.Teal700
import com.qjh.eyehelp.ui.theme.White

/**
 * 意见反馈：说明横幅 + 反馈类型选择 + 多行输入 + 提交 + 我的反馈记录。
 * 只负责渲染与回调，校验、提交与历史记录都由 FeedbackViewModel 管理。
 */
@Composable
fun FeedbackScreen(
    state: FeedbackViewModel.UiState,
    onBack: () -> Unit,
    onTypeChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSubmittedConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_feedback),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Banner()
            Column(modifier = Modifier.padding(horizontal = EyeHelpSpacing.screenHorizontal)) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                RequiredLabel(textRes = R.string.txt_feedbackType)
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                TypeSelector(type = state.type, onTypeChange = onTypeChange)
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                RequiredLabel(textRes = R.string.txt_yourFeedback)
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                ContentField(
                    content = state.content,
                    onContentChange = onContentChange,
                    enabled = !state.submitting,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_submit),
                    onClick = onSubmit,
                    loading = state.submitting,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
                Text(
                    text = stringResource(R.string.txt_myFeedback),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                if (state.loaded && state.feedbacks.isEmpty()) {
                    Text(
                        text = stringResource(R.string.txt_feedbackEmpty),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral400,
                        modifier = Modifier.padding(vertical = EyeHelpSpacing.md),
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md)) {
                        state.feedbacks.forEach { record ->
                            FeedbackRecordCard(record = record)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            }
        }
    }

    if (state.submitted) {
        AlertDialog(
            onDismissRequest = onSubmittedConfirm,
            title = { Text(text = stringResource(R.string.txt_feedbackSubmit_result)) },
            text = { Text(text = stringResource(R.string.txt_feedbackSubmit_successfully)) },
            confirmButton = {
                TextButton(onClick = onSubmittedConfirm) {
                    Text(text = stringResource(R.string.txt_ok))
                }
            },
            shape = EyeHelpShapes.large,
            containerColor = White,
        )
    }
}

/** 顶部说明横幅：品牌渐变底，仅展示反馈入口的说明文案 */
@Composable
private fun Banner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Teal600, Teal500)))
            .padding(EyeHelpSpacing.screenHorizontal),
    ) {
        Text(
            text = stringResource(R.string.description_feedback).trim(),
            style = MaterialTheme.typography.bodyMedium,
            color = White,
            lineHeight = 22.sp,
        )
    }
}

/** 带红色必填星号的字段标题 */
@Composable
private fun RequiredLabel(@StringRes textRes: Int) {
    Row {
        Text(
            text = stringResource(R.string.txt_required),
            style = MaterialTheme.typography.bodyMedium,
            color = Red500,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral700,
        )
    }
}

/** 反馈类型选择：选中的实心青绿，未选中的白底描边 */
@Composable
private fun TypeSelector(type: String, onTypeChange: (String) -> Unit) {
    Row {
        TypeChip(
            label = stringResource(R.string.txt_suggestions),
            selected = type == FeedbackViewModel.TYPE_SUGGESTION,
            onClick = { onTypeChange(FeedbackViewModel.TYPE_SUGGESTION) },
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.lg))
        TypeChip(
            label = stringResource(R.string.txt_complaint),
            selected = type == FeedbackViewModel.TYPE_COMPLAINT,
            onClick = { onTypeChange(FeedbackViewModel.TYPE_COMPLAINT) },
        )
    }
}

@Composable
private fun TypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .width(120.dp)
            .background(
                color = if (selected) Teal600 else White,
                shape = EyeHelpShapes.medium,
            )
            .border(
                width = 1.dp,
                color = if (selected) Teal600 else Neutral200,
                shape = EyeHelpShapes.medium,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) White else Teal600,
        )
    }
}

/** 多行反馈输入框：无浮动标签，用占位提示，最少展示 8 行 */
@Composable
private fun ContentField(
    content: String,
    onContentChange: (String) -> Unit,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = content,
        onValueChange = onContentChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp),
        enabled = enabled,
        placeholder = {
            Text(
                text = stringResource(R.string.txt_inputYourFeedback),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral400,
            )
        },
        shape = EyeHelpShapes.medium,
        minLines = 8,
        maxLines = 12,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Neutral900,
            unfocusedTextColor = Neutral900,
            focusedContainerColor = White,
            unfocusedContainerColor = White,
            focusedBorderColor = Teal500,
            unfocusedBorderColor = Neutral200,
            cursorColor = Teal500,
        ),
    )
}

/** 单条反馈记录：类型 + 处理状态 + 内容 + 时间 + 可选的管理员回复 */
@Composable
private fun FeedbackRecordCard(record: FeedbackViewModel.FeedbackRecord) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(
                        if (record.type == FeedbackViewModel.TYPE_COMPLAINT) {
                            R.string.txt_complaint
                        } else {
                            R.string.txt_suggestions
                        },
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                )
                Spacer(modifier = Modifier.weight(1f))
                StatusChip(status = record.status)
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = record.content,
                style = MaterialTheme.typography.bodyMedium,
                color = Teal700,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = record.createdAt,
                style = MaterialTheme.typography.bodySmall,
                color = Neutral400,
            )
            if (record.reply != null) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                Text(
                    text = stringResource(R.string.txt_feedbackReplyPrefix, record.reply),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral700,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Teal100, EyeHelpShapes.small)
                        .padding(EyeHelpSpacing.sm),
                )
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val replied = status == FeedbackViewModel.STATUS_REPLIED
    Text(
        text = stringResource(
            if (replied) R.string.txt_feedbackStatusReplied else R.string.txt_feedbackStatusOpen,
        ),
        style = MaterialTheme.typography.labelSmall,
        color = if (replied) Green500 else Amber500,
        modifier = Modifier
            .background(if (replied) Green100 else Amber100, EyeHelpShapes.small)
            .padding(horizontal = EyeHelpSpacing.sm, vertical = 2.dp),
    )
}
