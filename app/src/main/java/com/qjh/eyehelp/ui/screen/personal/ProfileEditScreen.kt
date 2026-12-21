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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/** 个人信息里可修改的字段 */
private const val FIELD_NAME = "name"
private const val FIELD_AGE = "age"
private const val FIELD_SEX = "sex"

/**
 * 个人信息：姓名、年龄、性别可点开弹窗修改，手机号为登录账号仅展示。
 * 资料读取与保存由 ProfileEditViewModel 负责，界面只维护正在编辑的字段与草稿。
 */
@Composable
fun ProfileEditScreen(
    state: ProfileEditViewModel.UiState,
    onBack: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAge: (String) -> Unit,
    onUpdateSex: (String) -> Unit,
) {
    var editingField by rememberSaveable { mutableStateOf("") }
    var draft by rememberSaveable { mutableStateOf("") }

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
                        editingField = FIELD_NAME
                    },
                )
                RowDivider()
                FieldRow(
                    labelRes = R.string.txt_age,
                    value = state.age?.toString().orEmpty(),
                    onClick = {
                        draft = state.age?.toString().orEmpty()
                        editingField = FIELD_AGE
                    },
                )
                RowDivider()
                FieldRow(
                    labelRes = R.string.txt_sex,
                    value = sexLabel(state.sex),
                    onClick = {
                        draft = state.sex.orEmpty()
                        editingField = FIELD_SEX
                    },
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

    if (editingField == FIELD_NAME || editingField == FIELD_AGE) {
        val isAge = editingField == FIELD_AGE
        InputDialog(
            title = stringResource(R.string.txt_change) + stringResource(
                if (isAge) R.string.txt_age else R.string.txt_name,
            ),
            value = draft,
            numeric = isAge,
            onValueChange = { draft = it },
            onDismiss = { editingField = "" },
            onConfirm = {
                val value = draft
                editingField = ""
                if (isAge) {
                    onUpdateAge(value)
                } else {
                    onUpdateName(value)
                }
            },
        )
    }

    if (editingField == FIELD_SEX) {
        SexDialog(
            selected = draft,
            onSelect = { draft = it },
            onDismiss = { editingField = "" },
            onConfirm = {
                val value = draft
                editingField = ""
                onUpdateSex(value)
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
            text = value,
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

/** 姓名与年龄共用的单行输入弹窗，年龄弹出数字键盘 */
@Composable
private fun InputDialog(
    title: String,
    value: String,
    numeric: Boolean,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = EyeHelpShapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text,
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

/** 性别选择弹窗：男 / 女 二选一，确认后交给 ViewModel 保存 */
@Composable
private fun SexDialog(
    selected: String,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.txt_change) + stringResource(R.string.txt_sex)) },
        text = {
            Column {
                SexOption(
                    label = stringResource(R.string.txt_male),
                    selected = selected == ProfileEditViewModel.SEX_MALE,
                    onClick = { onSelect(ProfileEditViewModel.SEX_MALE) },
                )
                SexOption(
                    label = stringResource(R.string.txt_female),
                    selected = selected == ProfileEditViewModel.SEX_FEMALE,
                    onClick = { onSelect(ProfileEditViewModel.SEX_FEMALE) },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = selected == ProfileEditViewModel.SEX_MALE ||
                    selected == ProfileEditViewModel.SEX_FEMALE,
            ) {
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

@Composable
private fun SexOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Teal500),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
        )
    }
}

/** 性别取值映射为界面文案，未设置时显示“未设置” */
@Composable
private fun sexLabel(sex: String?): String = when (sex) {
    ProfileEditViewModel.SEX_MALE -> stringResource(R.string.txt_male)
    ProfileEditViewModel.SEX_FEMALE -> stringResource(R.string.txt_female)
    else -> stringResource(R.string.txt_unknown)
}
