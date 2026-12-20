package com.qjh.eyehelp.ui.screen.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpCard
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.theme.Teal700

/**
 * 验证码登录页：渐变品牌头 + 卡片式表单，业务动作全部委托给 [LoginViewModel]。
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onRegisterWithToken: (phone: String, registrationToken: String?) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.navigateHome) {
        if (state.navigateHome) {
            onLoginSuccess()
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        val text = when (message) {
            LoginMessage.CodeSent -> context.getString(R.string.txt_sent)
            is LoginMessage.DebugCode -> context.getString(R.string.msg_debugCode, message.code)
            LoginMessage.LoginSuccess -> context.getString(R.string.tips_loginSuccessfully)
        }
        viewModel.onMessageShown()
        snackbarHostState.showSnackbar(text)
    }

    if (state.showRegisterPrompt) {
        AlertDialog(
            onDismissRequest = viewModel::dismissRegisterPrompt,
            title = { Text(text = stringResource(R.string.txt_register)) },
            text = { Text(text = stringResource(R.string.msg_register)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissRegisterPrompt()
                        viewModel.clearCode()
                        onRegisterWithToken(state.phone, state.registrationToken)
                    },
                ) {
                    Text(text = stringResource(R.string.txt_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRegisterPrompt) {
                    Text(text = stringResource(R.string.txt_cancel))
                }
            },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            LoginHeader()
            EyeHelpCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-40).dp),
            ) {
                Text(
                    text = stringResource(R.string.login_form_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.login_form_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                EyeHelpTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = stringResource(R.string.txt_phoneNumber),
                    placeholder = stringResource(R.string.login_phone_placeholder),
                    keyboardType = KeyboardType.Phone,
                    enabled = !state.loading,
                )
                Spacer(modifier = Modifier.height(12.dp))
                EyeHelpTextField(
                    value = state.code,
                    onValueChange = viewModel::onCodeChange,
                    label = stringResource(R.string.txt_captcha),
                    placeholder = stringResource(R.string.login_code_placeholder),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    enabled = !state.loading,
                    trailingContent = {
                        TextButton(
                            onClick = viewModel::sendCode,
                            enabled = state.countdown == 0 && !state.loading,
                        ) {
                            Text(
                                text = if (state.countdown > 0) {
                                    stringResource(R.string.login_countdown_seconds, state.countdown)
                                } else {
                                    stringResource(R.string.txt_send)
                                },
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    },
                )
                val errorText = state.errorMessage ?: state.errorRes?.let { stringResource(it) }
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_login),
                    onClick = viewModel::login,
                    loading = state.loading,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.login_no_account),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = onRegisterClick, enabled = !state.loading) {
                        Text(
                            text = stringResource(R.string.txt_register),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.primary, Teal700),
                ),
                shape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 28.dp, top = 24.dp, end = 28.dp),
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = Color.White,
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_eyehelp_logo),
                    contentDescription = stringResource(R.string.cd_headerImg),
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.login_welcome_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_welcome_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f),
            )
        }
    }
}
