package com.qjh.eyehelp.ui.screen.vision

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral900

/**
 * 填写视力数据的表单：四组左右眼原始输入文本，留空表示未填写。
 * 文本到数值的转换与校验分别由 Activity、WriteVisionDataViewModel 处理。
 */
data class VisionDataForm(
    val visualAcuityLeft: String = "",
    val visualAcuityRight: String = "",
    val correctedVisionLeft: String = "",
    val correctedVisionRight: String = "",
    val axialLengthLeft: String = "",
    val axialLengthRight: String = "",
    val intraocularPressureLeft: String = "",
    val intraocularPressureRight: String = "",
)

/**
 * 填写视力数据：四组（裸眼视力 / 矫正视力 / 眼轴长度 / 眼压）左右眼输入 + 提交。
 * 只负责收集输入与渲染，提交与必填校验交给 WriteVisionDataViewModel。
 */
@Composable
fun WriteVisionDataScreen(
    submitting: Boolean,
    onBack: () -> Unit,
    onSubmit: (VisionDataForm) -> Unit,
) {
    var visualAcuityLeft by rememberSaveable { mutableStateOf("") }
    var visualAcuityRight by rememberSaveable { mutableStateOf("") }
    var correctedVisionLeft by rememberSaveable { mutableStateOf("") }
    var correctedVisionRight by rememberSaveable { mutableStateOf("") }
    var axialLengthLeft by rememberSaveable { mutableStateOf("") }
    var axialLengthRight by rememberSaveable { mutableStateOf("") }
    var intraocularPressureLeft by rememberSaveable { mutableStateOf("") }
    var intraocularPressureRight by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_writeVisionData),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            MetricGroup(
                titleRes = R.string.txt_visualAcuity,
                left = visualAcuityLeft,
                onLeftChange = { visualAcuityLeft = it },
                right = visualAcuityRight,
                onRightChange = { visualAcuityRight = it },
            )
            GroupDivider()
            MetricGroup(
                titleRes = R.string.txt_correctedVision,
                left = correctedVisionLeft,
                onLeftChange = { correctedVisionLeft = it },
                right = correctedVisionRight,
                onRightChange = { correctedVisionRight = it },
            )
            GroupDivider()
            MetricGroup(
                titleRes = R.string.txt_axialLength,
                left = axialLengthLeft,
                onLeftChange = { axialLengthLeft = it },
                right = axialLengthRight,
                onRightChange = { axialLengthRight = it },
            )
            GroupDivider()
            MetricGroup(
                titleRes = R.string.txt_intraocularPressure,
                left = intraocularPressureLeft,
                onLeftChange = { intraocularPressureLeft = it },
                right = intraocularPressureRight,
                onRightChange = { intraocularPressureRight = it },
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
        EyeHelpPrimaryButton(
            text = stringResource(R.string.txt_submit),
            onClick = {
                onSubmit(
                    VisionDataForm(
                        visualAcuityLeft = visualAcuityLeft,
                        visualAcuityRight = visualAcuityRight,
                        correctedVisionLeft = correctedVisionLeft,
                        correctedVisionRight = correctedVisionRight,
                        axialLengthLeft = axialLengthLeft,
                        axialLengthRight = axialLengthRight,
                        intraocularPressureLeft = intraocularPressureLeft,
                        intraocularPressureRight = intraocularPressureRight,
                    ),
                )
            },
            loading = submitting,
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.lg,
            ),
        )
    }
}

/** 一组指标：居中标题 + 左右眼两个输入框 */
@Composable
private fun MetricGroup(
    @StringRes titleRes: Int,
    left: String,
    onLeftChange: (String) -> Unit,
    right: String,
    onRightChange: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
        ) {
            EyeField(
                value = left,
                onValueChange = onLeftChange,
                label = stringResource(R.string.txt_leftEye),
                modifier = Modifier.weight(1f),
            )
            EyeField(
                value = right,
                onValueChange = onRightChange,
                label = stringResource(R.string.txt_rightEye),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 数值输入框：仅小数键盘，未填写时显示“empty”占位 */
@Composable
private fun EyeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    EyeHelpTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = stringResource(R.string.txt_empty),
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Next,
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = EyeHelpSpacing.lg),
        thickness = 1.dp,
        color = Neutral100,
    )
}
