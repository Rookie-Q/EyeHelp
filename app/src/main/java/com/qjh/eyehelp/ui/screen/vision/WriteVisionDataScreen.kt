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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.White

/** 填写视力数据的原始输入，留空表示该项目未检查。 */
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

/** 单组表单容器、明确必填项、数值示例和单位，提交按钮固定在底部。 */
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
            .background(Neutral50)
            .imePadding(),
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
            Text(
                text = stringResource(R.string.vision_form_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                modifier = Modifier.padding(vertical = EyeHelpSpacing.lg),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EyeHelpShapes.large,
                color = White,
            ) {
                Column {
                    MetricGroup(
                        titleRes = R.string.txt_visualAcuity,
                        hintRes = R.string.vision_form_acuity_hint,
                        required = true,
                        left = visualAcuityLeft,
                        onLeftChange = { visualAcuityLeft = it },
                        right = visualAcuityRight,
                        onRightChange = { visualAcuityRight = it },
                        placeholder = "0.8",
                    )
                    GroupDivider()
                    MetricGroup(
                        titleRes = R.string.txt_correctedVision,
                        hintRes = R.string.vision_form_optional_hint,
                        left = correctedVisionLeft,
                        onLeftChange = { correctedVisionLeft = it },
                        right = correctedVisionRight,
                        onRightChange = { correctedVisionRight = it },
                        placeholder = "1.0",
                    )
                    GroupDivider()
                    MetricGroup(
                        titleRes = R.string.txt_axialLength,
                        hintRes = R.string.vision_form_axial_hint,
                        left = axialLengthLeft,
                        onLeftChange = { axialLengthLeft = it },
                        right = axialLengthRight,
                        onRightChange = { axialLengthRight = it },
                        placeholder = "23.4",
                        unit = "mm",
                    )
                    GroupDivider()
                    MetricGroup(
                        titleRes = R.string.txt_intraocularPressure,
                        hintRes = R.string.vision_form_pressure_hint,
                        left = intraocularPressureLeft,
                        onLeftChange = { intraocularPressureLeft = it },
                        right = intraocularPressureRight,
                        onRightChange = { intraocularPressureRight = it },
                        placeholder = "15.0",
                        unit = "mmHg",
                    )
                }
            }
            Text(
                text = stringResource(R.string.vision_form_note),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                modifier = Modifier.padding(vertical = EyeHelpSpacing.lg),
            )
        }
        Surface(
            color = White,
            shadowElevation = 8.dp,
        ) {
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
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(
                        horizontal = EyeHelpSpacing.screenHorizontal,
                        vertical = EyeHelpSpacing.md,
                    ),
            )
        }
    }
}

@Composable
private fun MetricGroup(
    @StringRes titleRes: Int,
    @StringRes hintRes: Int,
    left: String,
    onLeftChange: (String) -> Unit,
    right: String,
    onRightChange: (String) -> Unit,
    placeholder: String,
    required: Boolean = false,
    unit: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(EyeHelpSpacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Neutral900,
            )
            if (required) {
                Text(
                    text = " *",
                    style = MaterialTheme.typography.titleMedium,
                    color = Red500,
                )
            }
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
        Text(
            text = stringResource(hintRes),
            style = MaterialTheme.typography.bodySmall,
            color = Neutral500,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
        ) {
            EyeField(
                value = left,
                onValueChange = onLeftChange,
                label = stringResource(R.string.vision_left_eye_label),
                placeholder = placeholder,
                unit = unit,
                modifier = Modifier.weight(1f),
            )
            EyeField(
                value = right,
                onValueChange = onRightChange,
                label = stringResource(R.string.vision_right_eye_label),
                placeholder = placeholder,
                unit = unit,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun EyeField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    unit: String?,
    modifier: Modifier = Modifier,
) {
    EyeHelpTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Next,
        trailingContent = unit?.let { unitText ->
            {
                Text(
                    text = unitText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Neutral500,
                )
            }
        },
    )
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
        thickness = 1.dp,
        color = Neutral100,
    )
}
