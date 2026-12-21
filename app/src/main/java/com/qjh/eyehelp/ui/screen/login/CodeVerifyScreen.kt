package com.qjh.eyehelp.ui.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral200
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 验证码页：6 个独立格子承载一个隐藏输入框，支持整串粘贴；
 * 输入满 6 位自动提交校验，校验通过由 Activity 决定进主页还是补全资料。
 */
@Composable
fun CodeVerifyScreen(viewModel: LoginViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = loginMessageText(state.message)

    LaunchedEffect(messageText) {
        val text = messageText ?: return@LaunchedEffect
        viewModel.onMessageShown()
        snackbarHostState.showSnackbar(text)
    }

    Scaffold(
        containerColor = Neutral50,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            EyeHelpBackTopBar(
                title = stringResource(R.string.login_code_title),
                onBack = viewModel::backToPhone,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = EyeHelpSpacing.xxl),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.login_code_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Neutral900,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                Text(
                    text = stringResource(R.string.login_code_sent_to, COUNTRY_CODE + " " + state.phone),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
                CodeCells(
                    code = state.code,
                    enabled = !state.loading,
                    onCodeChange = viewModel::onCodeChange,
                )
                val errorText = state.errorMessage ?: state.errorRes?.let { stringResource(it) }
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
                TextButton(
                    onClick = viewModel::resendCode,
                    enabled = state.countdown == 0 && !state.loading,
                ) {
                    Text(
                        text = if (state.countdown > 0) {
                            stringResource(R.string.login_countdown_seconds, state.countdown)
                        } else {
                            stringResource(R.string.login_code_resend)
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_login),
                    onClick = viewModel::verifyCode,
                    loading = state.loading,
                    enabled = state.code.length == CODE_LENGTH,
                )
            }
        }
    }
}

/**
 * 六格验证码：一个透明输入框铺满整块区域，长按可整串粘贴，
 * 下方按位渲染的格子只负责展示，聚焦位置用青绿描边标出。
 */
@Composable
private fun CodeCells(
    code: String,
    enabled: Boolean,
    onCodeChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CELL_HEIGHT),
    ) {
        BasicTextField(
            value = code,
            onValueChange = { input ->
                onCodeChange(input.filter { it.isDigit() }.take(CODE_LENGTH))
            },
            modifier = Modifier
                .matchParentSize()
                .focusRequester(focusRequester),
            enabled = enabled,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Color.Transparent),
            cursorBrush = SolidColor(Color.Transparent),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
        ) {
            repeat(CODE_LENGTH) { index ->
                CodeCell(
                    digit = code.getOrNull(index),
                    focused = index == code.length && enabled,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CodeCell(digit: Char?, focused: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(CELL_HEIGHT)
            .background(White, EyeHelpShapes.medium)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Teal600
                    digit != null -> Neutral400
                    else -> Neutral200
                },
                shape = EyeHelpShapes.medium,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit?.toString().orEmpty(),
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 22.sp,
            color = Neutral900,
        )
    }
}

/** 验证码位数，与服务端校验规则保持一致 */
private const val CODE_LENGTH = 6

/** 区号展示值，与登录页保持一致 */
private const val COUNTRY_CODE = "+86"

private val CELL_HEIGHT = 56.dp
