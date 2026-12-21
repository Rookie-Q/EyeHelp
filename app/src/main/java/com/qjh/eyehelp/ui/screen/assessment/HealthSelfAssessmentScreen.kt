package com.qjh.eyehelp.ui.screen.assessment

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.HealthAnswerBody
import com.qjh.eyehelp.data.remote.HealthAssessmentDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White
import com.qjh.eyehelp.utils.ToastUtils

/** 未作答 */
private const val ANSWER_NONE = -1

/** 选择“是” */
private const val ANSWER_YES = 1

/** 选择“否” */
private const val ANSWER_NO = 0

/**
 * 健康自评：题目逐条作答（是 / 否），提交后由服务端计分并弹出结果。
 * 题目文案取自 string-array，作答状态与结果弹窗由界面维护，
 * 提交与计分交给 HealthSelfAssessmentViewModel。
 */
@Composable
fun HealthSelfAssessmentScreen(
    submitting: Boolean,
    result: HealthAssessmentDto?,
    onBack: () -> Unit,
    onSubmit: (List<HealthAnswerBody>) -> Unit,
    onConsumeResult: () -> Unit,
    onClose: () -> Unit,
) {
    val questions = stringArrayResource(R.array.assessment_questions).toList()
    var answers by rememberSaveable { mutableStateOf(List(questions.size) { ANSWER_NONE }) }
    val firstUnanswered = answers.indexOfFirst { it == ANSWER_NONE }
    val context = LocalContext.current
    // 未答完的提示文案在组合中解析，避免在点击回调里直接读取资源
    val questionRequiredText = stringResource(
        R.string.msg_questionRequired,
        (firstUnanswered + 1).coerceAtLeast(1),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_healthSelfAssessment),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = EyeHelpSpacing.screenHorizontal,
                end = EyeHelpSpacing.screenHorizontal,
                top = EyeHelpSpacing.md,
                bottom = EyeHelpSpacing.lg,
            ),
        ) {
            item {
                Text(
                    text = stringResource(R.string.txt_eyeHabitAssessment),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                    modifier = Modifier.padding(bottom = EyeHelpSpacing.sm),
                )
            }
            itemsIndexed(questions) { index, question ->
                QuestionItem(
                    index = index,
                    question = question,
                    answer = answers.getOrElse(index) { ANSWER_NONE },
                    onAnswer = { value ->
                        answers = answers.toMutableList().apply { set(index, value) }
                    },
                )
            }
            item {
                Text(
                    text = stringResource(R.string.txt_questionnaireDescription),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral900,
                    modifier = Modifier.padding(vertical = EyeHelpSpacing.md),
                )
            }
            item {
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_submit),
                    onClick = {
                        if (firstUnanswered >= 0) {
                            // 未答完时提示第一道未作答的题目（与旧版一致，用 Toast 提示）
                            ToastUtils.showShortCenter(context, questionRequiredText)
                            return@EyeHelpPrimaryButton
                        }
                        onSubmit(
                            answers.mapIndexed { index, value ->
                                HealthAnswerBody(index, value == ANSWER_YES)
                            },
                        )
                    },
                    loading = submitting,
                )
            }
        }
    }

    if (result != null) {
        AssessmentResultDialog(
            score = result.score,
            level = result.level,
            onRetest = {
                // 重新测评：清空作答并清除服务端结果
                answers = List(questions.size) { ANSWER_NONE }
                onConsumeResult()
            },
            onClose = {
                onConsumeResult()
                onClose()
            },
        )
    }
}

/** 单道题目：题干 + 是 / 否 两个单选项 */
@Composable
private fun QuestionItem(
    index: Int,
    question: String,
    answer: Int,
    onAnswer: (Int) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = EyeHelpSpacing.sm)) {
        Row {
            Text(
                text = stringResource(R.string.txt_required),
                style = MaterialTheme.typography.bodyMedium,
                color = Red500,
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Text(
                text = stringResource(R.string.txt_questionTitle, index + 1, question),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
        AnswerOption(
            labelRes = R.string.txt_yes,
            selected = answer == ANSWER_YES,
            onClick = { onAnswer(ANSWER_YES) },
        )
        HorizontalDivider(thickness = 1.dp, color = Neutral100)
        AnswerOption(
            labelRes = R.string.txt_no,
            selected = answer == ANSWER_NO,
            onClick = { onAnswer(ANSWER_NO) },
        )
        HorizontalDivider(thickness = 1.dp, color = Neutral100)
    }
}

@Composable
private fun AnswerOption(@StringRes labelRes: Int, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = EyeHelpSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Teal500),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
        )
    }
}

/** 结果弹窗：得分 + 等级，可重新测评或关闭页面，不可点击外部取消 */
@Composable
private fun AssessmentResultDialog(
    score: Int,
    level: String,
    onRetest: () -> Unit,
    onClose: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = stringResource(R.string.txt_tips)) },
        text = {
            Text(
                text = stringResource(R.string.msg_evaluationCompleted) +
                    score + stringResource(R.string.txt_points) +
                    stringResource(R.string.msg_assessmentLevel, level),
            )
        },
        confirmButton = {
            TextButton(onClick = onRetest) {
                Text(text = stringResource(R.string.txt_retest))
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text(text = stringResource(R.string.txt_close))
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
