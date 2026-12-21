package com.qjh.eyehelp.ui.screen.personal

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.NumberPickerDialog
import com.qjh.eyehelp.ui.components.OptionPickerDialog
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/** 性别取值与服务端枚举一致 */
private const val SEX_MALE = "MALE"
private const val SEX_FEMALE = "FEMALE"

/** 年龄可选范围，与服务端校验保持一致 */
private const val MIN_AGE = 1
private const val MAX_AGE = 120

/**
 * 个人信息：姓名弹输入框，年龄与性别弹居中选择器，手机号为登录账号仅展示。
 * 资料读取与保存由 ProfileEditViewModel 负责。
 */
@Composable
fun ProfileEditScreen(
    state: ProfileEditViewModel.UiState,
    onBack: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAge: (Int) -> Unit,
    onUpdateSex: (String) -> Unit,
) {
    var editingName by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var showAgePicker by rememberSaveable { mutableStateOf(false) }
    var showSexPicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_personalInfo),
            onBack = onBack,
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EyeHelpSpacing.md),
            shape = EyeHelpShapes.large,
            color = White,
            shadowElevation = 2.dp,
        ) {
            Column {
                FieldRow(
                    labelRes = R.string.txt_name,
                    value = state.name,
                    onClick = {
                        draft = state.name
                        editingName = true
                    },
                )
                RowDivider()
                FieldRow(
                    labelRes = R.string.txt_age,
                    value = state.age?.toString().orEmpty(),
                    onClick = { showAgePicker = true },
                )
                RowDivider()
                FieldRow(
                    labelRes = R.string.txt_sex,
                    value = sexLabel(state.sex),
                    onClick = { showSexPicker = true },
                )
                RowDivider()
                // 手机号是登录账号，只展示不可修改
                FieldRow(
                    labelRes = R.string.txt_phoneNumber,
                    value = state.phone,
                    onClick = null,
                )
            }
        }
    }

    if (editingName) {
        NameDialog(
            value = draft,
            onValueChange = { draft = it },
            onDismiss = { editingName = false },
            onConfirm = {
                val value = draft
                editingName = false
                onUpdateName(value)
            },
        )
    }

    if (showAgePicker) {
        NumberPickerDialog(
            title = stringResource(R.string.picker_age_title),
            values = MIN_AGE..MAX_AGE,
            selected = state.age,
            onDismiss = { showAgePicker = false },
            onConfirm = {
                showAgePicker = false
                onUpdateAge(it)
            },
        )
    }

    if (showSexPicker) {
        OptionPickerDialog(
            title = stringResource(R.string.txt_sex),
            options = listOf(
                SEX_MALE to stringResource(R.string.txt_male),
                SEX_FEMALE to stringResource(R.string.txt_female),
            ),
            selectedKey = state.sex,
            onDismiss = { showSexPicker = false },
            onConfirm = {
                showSexPicker = false
                onUpdateSex(it)
            },
        )
    }
}

/** 资料行：标题 + 取值，可编辑的行右侧带箭头，手机号等只读行不可点击 */
@Composable
private fun FieldRow(@StringRes labelRes: Int, value: String, onClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = EyeHelpSpacing.cardPadding, vertical = EyeHelpSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value.ifEmpty { stringResource(R.string.txt_unknown) },
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
        )
        if (onClick != null) {
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Image(
                painter = painterResource(R.drawable.bg_more),
                contentDescription = stringResource(R.string.cd_openSubPage),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = EyeHelpSpacing.cardPadding),
        thickness = 1.dp,
        color = Neutral100,
    )
}

/** 姓名修改弹窗：唯一还需要键盘输入的字段 */
@Composable
private fun NameDialog(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.txt_change) + stringResource(R.string.txt_name)) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = EyeHelpShapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Neutral900,
                    unfocusedTextColor = Neutral900,
                    focusedBorderColor = Teal500,
                    unfocusedBorderColor = Neutral200,
                    cursorColor = Teal500,
                ),
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.txt_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.txt_cancel))
            }
        },
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}

/** 性别取值映射为界面文案，未设置时显示“未设置” */
@Composable
private fun sexLabel(sex: String?): String = when (sex) {
    SEX_MALE -> stringResource(R.string.txt_male)
    SEX_FEMALE -> stringResource(R.string.txt_female)
    else -> stringResource(R.string.txt_unknown)
}
