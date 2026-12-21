package com.qjh.eyehelp.ui.screen.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpCard
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.White

/**
 * 注册页：品牌 logo + 表单卡片（手机号、验证码、姓名、年龄），
 * 只负责渲染与回调，手机号校验、验证码发送倒计时与注册请求都由 RegisterViewModel 管理。
 */
@Composable
fun RegisterScreen(
    state: RegisterViewModel.UiState,
    phone: String,
    captcha: String,
    name: String,
    age: String,
    onPhoneChange: (String) -> Unit,
    onCaptchaChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onSendCaptcha: () -> Unit,
    onRegister: () -> Unit,
    onGotoLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_register),
            onBack = onGotoLogin,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            RegisterHeader(onGotoLogin = onGotoLogin)
            EyeHelpCard(
                modifier = Modifier.padding(horizontal = EyeHelpSpacing.screenHorizontal),
            ) {
                EyeHelpTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = stringResource(R.string.txt_phoneNumber),
                    placeholder = stringResource(R.string.login_phone_placeholder),
                    keyboardType = KeyboardType.Phone,
                    enabled = !state.loading,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                EyeHelpTextField(
                    value = captcha,
                    onValueChange = onCaptchaChange,
                    label = stringResource(R.string.txt_captcha),
                    placeholder = stringResource(R.string.login_code_placeholder),
                    keyboardType = KeyboardType.Number,
                    enabled = !state.loading,
                    trailingContent = {
                        SendCaptchaButton(state = state, onSendCaptcha = onSendCaptcha)
                    },
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                EyeHelpTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = stringResource(R.string.txt_name),
                    enabled = !state.loading,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                EyeHelpTextField(
                    value = age,
                    onValueChange = onAgeChange,
                    label = stringResource(R.string.txt_age),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !state.loading,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_register),
                    onClick = onRegister,
                    loading = state.loading,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            }
        }
    }
}

/** 页头：品牌 logo + 右侧“去登录”入口，对应旧布局的头部图片与去登录按钮 */
@Composable
private fun RegisterHeader(onGotoLogin: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.xxl,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = White,
            shadowElevation = 2.dp,
        ) {
            Image(
                painter = painterResource(R.mipmap.ic_eyehelp_logo),
                contentDescription = stringResource(R.string.cd_headerImg),
                modifier = Modifier.padding(EyeHelpSpacing.sm),
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onGotoLogin) {
            Text(
                text = stringResource(R.string.txt_gotoLogin),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

/** 发送验证码按钮：倒计时中显示剩余秒数并禁用，倒计时结束后变为“重新发送” */
@Composable
private fun SendCaptchaButton(state: RegisterViewModel.UiState, onSendCaptcha: () -> Unit) {
    TextButton(
        onClick = onSendCaptcha,
        enabled = state.countdown == 0 && !state.loading,
    ) {
        Text(
            text = when {
                state.countdown > 0 ->
                    state.countdown.toString() + stringResource(R.string.txt_second)
                state.codeSent -> stringResource(R.string.txt_resend)
                else -> stringResource(R.string.txt_send)
            },
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
