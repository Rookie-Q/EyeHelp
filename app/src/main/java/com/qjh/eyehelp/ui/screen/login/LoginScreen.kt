package com.qjh.eyehelp.ui.screen.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpCard
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.components.OptionPickerDialog
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.Teal700

/**
 * 手机号登录页：区号 + 手机号 + 隐私协议勾选，点“下一步”后进入验证码页。
 * 页面只负责渲染，电话校验、协议校验与验证码发送都由 [LoginViewModel] 收敛。
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val messageText = loginMessageText(state.message)
    var showCountryPicker by rememberSaveable { mutableStateOf(false) }
    // 区号当前只有大陆可选，仍保留点击入口，后续扩展时只需往列表里加项
    val countryCode = stringResource(R.string.login_country_code)

    LaunchedEffect(messageText) {
        val text = messageText ?: return@LaunchedEffect
        viewModel.onMessageShown()
        snackbarHostState.showSnackbar(text)
    }

    if (showCountryPicker) {
        OptionPickerDialog(
            title = stringResource(R.string.txt_phoneNumber),
            options = listOf(COUNTRY_CODE_CHINA to countryCode),
            selectedKey = COUNTRY_CODE_CHINA,
            onDismiss = { showCountryPicker = false },
            onConfirm = { showCountryPicker = false },
        )
    }

    if (state.showAgreementSheet) {
        AgreementPromptSheet(
            onAgree = viewModel::agreeFromSheet,
            onDismiss = viewModel::dismissAgreementSheet,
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
                .navigationBarsPadding(),
        ) {
            LoginHeader()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = EyeHelpSpacing.xl),
                verticalArrangement = Arrangement.Center,
            ) {
                EyeHelpCard(modifier = Modifier.padding(horizontal = EyeHelpSpacing.screenHorizontal)) {
                    Text(
                        text = stringResource(R.string.login_form_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                    Text(
                        text = stringResource(R.string.login_form_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral500,
                    )
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CountryCodeChip(
                            text = COUNTRY_CODE,
                            onClick = { showCountryPicker = true },
                        )
                        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                        Box(modifier = Modifier.weight(1f)) {
                            EyeHelpTextField(
                                value = state.phone,
                                onValueChange = viewModel::onPhoneChange,
                                label = stringResource(R.string.txt_phoneNumber),
                                placeholder = stringResource(R.string.login_phone_placeholder),
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Done,
                                enabled = !state.loading,
                            )
                        }
                    }
                    val errorText = state.errorMessage ?: state.errorRes?.let { stringResource(it) }
                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                    AgreementRow(
                        agreed = state.agreed,
                        onAgreedChange = viewModel::onAgreedChange,
                        onOpenAgreement = viewModel::openAgreement,
                    )
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                    EyeHelpPrimaryButton(
                        text = stringResource(R.string.login_action_continue),
                        onClick = viewModel::continueWithPhone,
                        loading = state.loading,
                        enabled = state.phone.length == PHONE_LENGTH,
                    )
                }
            }
        }
    }

    val agreementKind = state.agreementKind
    if (agreementKind != null) {
        AgreementDialog(
            kind = agreementKind,
            onDismiss = viewModel::closeAgreement,
        )
    }
}

/** 页头：品牌渐变底 + logo + 欢迎语，高度比旧版收窄，给表单留足空间 */
@Composable
private fun LoginHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(
                brush = Brush.verticalGradient(listOf(Teal600, Teal700)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = EyeHelpSpacing.xxl),
            verticalArrangement = Arrangement.Center,
        ) {
            // Logo 自身已带透明背景，直接绘制在渐变底上，不再套白色圆底
            Image(
                painter = painterResource(R.mipmap.ic_eyehelp_logo),
                contentDescription = stringResource(R.string.cd_headerImg),
                modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            Text(
                text = stringResource(R.string.login_welcome_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxs))
            Text(
                text = stringResource(R.string.login_welcome_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
            )
        }
    }
}

/** 区号入口：点击弹出居中列表，当前仅大陆可选 */
@Composable
private fun CountryCodeChip(text: String, onClick: () -> Unit) {
    Surface(
        shape = EyeHelpShapes.medium,
        color = Teal100,
        modifier = Modifier.height(56.dp).clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = EyeHelpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = Teal700,
            )
        }
    }
}

/**
 * 协议勾选行：勾选框与整句协议文案排在同一行，
 * 两个协议名带下划线且可单独点击查看全文（点按位置落在哪个协议名就打开哪个）。
 */
@Composable
private fun AgreementRow(
    agreed: Boolean,
    onAgreedChange: (Boolean) -> Unit,
    onOpenAgreement: (AgreementKind) -> Unit,
) {
    val prefix = stringResource(R.string.login_agreement_prefix)
    val userText = stringResource(R.string.login_agreement_user)
    val connector = stringResource(R.string.login_agreement_connector)
    val privacyText = stringResource(R.string.login_agreement_privacy)

    // 记录两个协议名在整句中的字符区间，用于把点击落到对应协议
    val userStart = prefix.length
    val userEnd = userStart + userText.length
    val privacyStart = userEnd + connector.length
    val privacyEnd = privacyStart + privacyText.length

    val sentence = buildAnnotatedString {
        append(prefix)
        withStyle(SpanStyle(color = Teal600, textDecoration = TextDecoration.Underline)) {
            append(userText)
        }
        append(connector)
        withStyle(SpanStyle(color = Teal600, textDecoration = TextDecoration.Underline)) {
            append(privacyText)
        }
    }
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        // 去掉勾选框的 48dp 最小触摸区，让它与上方 +86 胶囊左边缘对齐且不挤占文案宽度
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Checkbox(
                checked = agreed,
                onCheckedChange = onAgreedChange,
                modifier = Modifier.size(20.dp),
                colors = CheckboxDefaults.colors(checkedColor = Teal600),
            )
        }
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Text(
            text = sentence,
            style = MaterialTheme.typography.labelSmall,
            color = Neutral500,
            onTextLayout = { textLayout = it },
            modifier = Modifier.pointerInput(userStart, privacyStart) {
                detectTapGestures { offset ->
                    val position = textLayout?.getOffsetForPosition(offset) ?: return@detectTapGestures
                    when (position) {
                        in userStart until userEnd -> onOpenAgreement(AgreementKind.USER)
                        in privacyStart until privacyEnd -> onOpenAgreement(AgreementKind.PRIVACY)
                    }
                }
            },
        )
    }
}

/** 大陆手机号长度，用于按钮可用性判断 */
private const val PHONE_LENGTH = 11

/** 区号展示值 */
private const val COUNTRY_CODE = "+86"

/** 区号选择项的 key */
private const val COUNTRY_CODE_CHINA = "CN"

/** 把 ViewModel 的一次性提示转成当前语言的文案 */
@Composable
internal fun loginMessageText(message: LoginMessage?): String? = when (message) {
    null -> null
    LoginMessage.CodeSent -> stringResource(R.string.txt_sent)
    is LoginMessage.DebugCode -> stringResource(R.string.msg_debugCode, message.code)
    LoginMessage.LoginSuccess -> stringResource(R.string.tips_loginSuccessfully)
}
