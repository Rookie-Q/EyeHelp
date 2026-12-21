package com.qjh.eyehelp.ui.screen.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpCard
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.components.NumberPickerDialog
import com.qjh.eyehelp.ui.components.OptionPickerDialog
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White

/** 资料补全用到的年龄范围，与服务端注册参数校验一致 */
private const val MIN_AGE = 1
private const val MAX_AGE = 120

/** 姓名长度上限，与旧注册页的输入限制保持一致 */
private const val NAME_MAX_LENGTH = 20

/**
 * 新用户资料补全：验证码通过后只在这里补姓名、年龄与性别，
 * 年龄与性别都用居中弹窗选择，避免弹键盘手输。
 */
@Composable
fun ProfileSetupScreen(
    loading: Boolean,
    onBack: () -> Unit,
    onSubmit: (name: String, age: Int, sex: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf<Int?>(null) }
    var sex by rememberSaveable { mutableStateOf("") }
    var showAgePicker by rememberSaveable { mutableStateOf(false) }
    var showSexPicker by rememberSaveable { mutableStateOf(false) }

    val ageText = age?.let { it.toString() + stringResource(R.string.txt_ageSuffix) }.orEmpty()
    val sexText = when (sex) {
        ProfileSex.MALE -> stringResource(R.string.txt_male)
        ProfileSex.FEMALE -> stringResource(R.string.txt_female)
        else -> ""
    }
    val canSubmit = !loading && name.isNotBlank() && age != null && sex.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.profile_setup_title),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.profile_setup_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Neutral900,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = stringResource(R.string.profile_setup_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            EyeHelpCard {
                EyeHelpTextField(
                    value = name,
                    onValueChange = { name = it.take(NAME_MAX_LENGTH) },
                    label = stringResource(R.string.txt_name),
                    enabled = !loading,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                PickerField(
                    label = stringResource(R.string.txt_age),
                    value = ageText,
                    onClick = { showAgePicker = true },
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                PickerField(
                    label = stringResource(R.string.txt_sex),
                    value = sexText,
                    onClick = { showSexPicker = true },
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.profile_setup_submit),
                    onClick = { onSubmit(name.trim(), age ?: MIN_AGE, sex) },
                    enabled = canSubmit,
                    loading = loading,
                )
            }
        }
    }

    if (showAgePicker) {
        NumberPickerDialog(
            title = stringResource(R.string.picker_age_title),
            values = MIN_AGE..MAX_AGE,
            selected = age,
            onDismiss = { showAgePicker = false },
            onConfirm = {
                age = it
                showAgePicker = false
            },
        )
    }

    if (showSexPicker) {
        OptionPickerDialog(
            title = stringResource(R.string.txt_sex),
            options = listOf(
                ProfileSex.MALE to stringResource(R.string.txt_male),
                ProfileSex.FEMALE to stringResource(R.string.txt_female),
            ),
            selectedKey = sex,
            onDismiss = { showSexPicker = false },
            onConfirm = {
                sex = it
                showSexPicker = false
            },
        )
    }
}

/** 点击弹出选择器的只读字段：左侧标题，右侧取值 + 箭头 */
@Composable
private fun PickerField(label: String, value: String, onClick: () -> Unit) {
    Surface(
        shape = EyeHelpShapes.medium,
        color = White,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = EyeHelpSpacing.md, vertical = EyeHelpSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = value.ifEmpty { stringResource(R.string.txt_unknown) },
                style = MaterialTheme.typography.bodyMedium,
                color = if (value.isEmpty()) Neutral500 else Neutral900,
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Image(
                painter = painterResource(R.drawable.bg_more),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** 性别取值，与服务端 Sex 枚举保持一致 */
object ProfileSex {
    const val MALE = "MALE"
    const val FEMALE = "FEMALE"
}
