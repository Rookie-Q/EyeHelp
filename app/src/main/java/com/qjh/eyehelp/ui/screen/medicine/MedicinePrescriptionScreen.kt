package com.qjh.eyehelp.ui.screen.medicine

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.PrescriptionDto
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
 * 中药配伍：推荐配伍 / 其他配伍两个列表 + 健康自评提示弹窗。
 * 只负责渲染，列表与弹窗状态由 MedicinePrescriptionViewModel 提供。
 */
@Composable
fun MedicinePrescriptionScreen(
    state: MedicinePrescriptionViewModel.UiState,
    onBack: () -> Unit,
    onPrescriptionClick: (PrescriptionDto) -> Unit,
    onPromptPositive: () -> Unit,
    onPromptNegative: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_medicinePrescription),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionTitle(title = stringResource(R.string.txt_recommendedPrescription))
            Column(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.md),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
            ) {
                state.recommended.forEach { prescription ->
                    PrescriptionCard(
                        prescription = prescription,
                        onClick = { onPrescriptionClick(prescription) },
                    )
                }
            }
            SectionTitle(title = stringResource(R.string.txt_otherPrescription))
            Column(
                modifier = Modifier.padding(
                    start = EyeHelpSpacing.md,
                    end = EyeHelpSpacing.md,
                    bottom = EyeHelpSpacing.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
            ) {
                state.others.forEach { prescription ->
                    PrescriptionCard(
                        prescription = prescription,
                        onClick = { onPrescriptionClick(prescription) },
                    )
                }
            }
        }
    }

    when (state.prompt) {
        MedicinePrescriptionViewModel.Prompt.CONFIRM_LEVEL -> AssessmentDialog(
            message = stringResource(R.string.msg_visionLevelConfirm, state.level),
            positiveRes = R.string.txt_yes,
            negativeRes = R.string.txt_no,
            onPositive = onPromptPositive,
            onNegative = onPromptNegative,
        )

        MedicinePrescriptionViewModel.Prompt.REQUIRED -> AssessmentDialog(
            message = stringResource(R.string.msg_assessmentRequired),
            positiveRes = R.string.txt_ok,
            negativeRes = R.string.txt_close,
            onPositive = onPromptPositive,
            onNegative = onPromptNegative,
        )

        null -> Unit
    }
}

/** 区块标题：品牌竖条 + 标题 */
@Composable
private fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 16.dp)
                .background(Teal500, EyeHelpShapes.extraSmall),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Neutral900,
        )
    }
}

/** 单条配伍：配伍名称 + 功能主治，点击进入详情 */
@Composable
private fun PrescriptionCard(prescription: PrescriptionDto, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.medium,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row {
                Text(
                    text = stringResource(R.string.prescription_name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Teal600,
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
                Text(
                    text = prescription.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Neutral900,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Row {
                Text(
                    text = stringResource(R.string.prescription_function),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Teal600,
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
                Text(
                    text = prescription.function,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral700,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** 自评提示弹窗：与旧版一致，必须选择按钮才能关闭 */
@Composable
private fun AssessmentDialog(
    message: String,
    @StringRes positiveRes: Int,
    @StringRes negativeRes: Int,
    onPositive: () -> Unit,
    onNegative: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = stringResource(R.string.txt_tips)) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onPositive) {
                Text(text = stringResource(positiveRes))
            }
        },
        dismissButton = {
            TextButton(onClick = onNegative) {
                Text(text = stringResource(negativeRes))
            }
        },
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}
