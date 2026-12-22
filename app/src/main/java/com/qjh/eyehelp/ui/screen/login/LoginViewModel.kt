package com.qjh.eyehelp.ui.screen.login

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.ApiClient
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.data.remote.SmsPurpose
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 登录流程状态：手机号步骤与验证码步骤共用一个 ViewModel，
 * 协议校验、发送倒计时、验证码校验与“未注册转资料补全”都在这里收敛。
 */
class LoginViewModel(
    private val authRepository: AuthRepository = AppRepositories.auth,
    private val countdownSeconds: Int = DEFAULT_COUNTDOWN_SECONDS,
) : ViewModel() {

    /** 两步登录：先填手机号，再填验证码 */
    enum class Step {
        PHONE,
        CODE,
    }

    /** 验证码通过但账号不存在时，带出注册令牌交给资料补全页 */
    data class RegistrationPrompt(
        val phone: String,
        val registrationToken: String,
    )

    data class UiState(
        val step: Step = Step.PHONE,
        val phone: String = "",
        val code: String = "",
        val agreed: Boolean = false,
        val loading: Boolean = false,
        val countdown: Int = 0,
        val showAgreementSheet: Boolean = false,
        val agreementKind: AgreementKind? = null,
        @StringRes val errorRes: Int? = null,
        val errorMessage: String? = null,
        val message: LoginMessage? = null,
        val navigateHome: Boolean = false,
        val registration: RegistrationPrompt? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var countdownJob: Job? = null

    fun onPhoneChange(input: String) {
        val digits = input.filter { it.isDigit() }.take(PHONE_LENGTH)
        _state.update { it.copy(phone = digits, errorRes = null, errorMessage = null) }
    }

    /**
     * 验证码输入：只保留数字，满 6 位立即提交校验，省掉一次点击。
     */
    fun onCodeChange(input: String) {
        val digits = input.filter { it.isDigit() }.take(CODE_LENGTH)
        _state.update { it.copy(code = digits, errorRes = null, errorMessage = null) }
        if (digits.length == CODE_LENGTH) {
            verifyCode()
        }
    }

    fun onAgreedChange(agreed: Boolean) {
        _state.update { it.copy(agreed = agreed) }
    }

    /** 点“下一步”：未同意协议时先弹底部提示，同意后才发送验证码 */
    fun continueWithPhone() {
        val current = _state.value
        if (!current.agreed) {
            _state.update { it.copy(showAgreementSheet = true) }
            return
        }
        if (!validatePhone(current.phone)) {
            return
        }
        sendCode()
    }

    /** 底部弹窗点“同意并继续”：勾上协议后直接走发送流程 */
    fun agreeFromSheet() {
        _state.update { it.copy(agreed = true, showAgreementSheet = false) }
        continueWithPhone()
    }

    fun dismissAgreementSheet() {
        _state.update { it.copy(showAgreementSheet = false) }
    }

    fun openAgreement(kind: AgreementKind) {
        _state.update { it.copy(agreementKind = kind) }
    }

    fun closeAgreement() {
        _state.update { it.copy(agreementKind = null) }
    }

    /** 验证码页的重新发送，沿用同一条发送链路 */
    fun resendCode() {
        if (_state.value.countdown > 0 || _state.value.loading) {
            return
        }
        sendCode()
    }

    fun verifyCode() {
        val current = _state.value
        if (current.loading) {
            return
        }
        if (current.code.length != CODE_LENGTH) {
            _state.update { it.copy(errorRes = R.string.enterTips_captcha_empty) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, errorRes = null, errorMessage = null) }
            try {
                val result = authRepository.verifySms(current.phone, current.code, SmsPurpose.LOGIN)
                val token = result.token
                val registrationToken = result.registrationToken
                if (result.registrationRequired || token == null) {
                    if (registrationToken.isNullOrEmpty()) {
                        _state.update {
                            it.copy(loading = false, errorRes = R.string.msg_requestFailed)
                        }
                    } else {
                        _state.update {
                            it.copy(
                                loading = false,
                                registration = RegistrationPrompt(current.phone, registrationToken),
                            )
                        }
                    }
                } else {
                    ApiClient.saveSession(token)
                    _state.update {
                        it.copy(
                            loading = false,
                            message = LoginMessage.LoginSuccess,
                            navigateHome = true,
                        )
                    }
                }
            } catch (e: ApiException) {
                _state.update {
                    it.copy(
                        loading = false,
                        errorMessage = e.message,
                        errorRes = if (e.message.isNullOrBlank()) {
                            e.messageRes.takeIf { it != 0 } ?: R.string.msg_requestFailed
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    /** 从验证码页返回手机号页，清掉上一次的验证码与错误 */
    fun backToPhone() {
        _state.update {
            it.copy(step = Step.PHONE, code = "", errorRes = null, errorMessage = null)
        }
    }

    fun onMessageShown() {
        _state.update { it.copy(message = null) }
    }

    /** 主页跳转由 Activity 消费一次，避免重组重复启动 */
    fun consumeNavigateHome() {
        _state.update { it.copy(navigateHome = false) }
    }

    fun consumeRegistrationPrompt() {
        _state.update { it.copy(registration = null) }
    }

    private fun sendCode() {
        val current = _state.value
        if (current.loading || current.countdown > 0) {
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, errorRes = null, errorMessage = null) }
            try {
                val result = authRepository.sendSms(current.phone, SmsPurpose.LOGIN)
                val debugCode = result.debugCode
                _state.update {
                    it.copy(
                        loading = false,
                        step = Step.CODE,
                        code = debugCode ?: "",
                        message = debugCode?.let { code -> LoginMessage.DebugCode(code) }
                            ?: LoginMessage.CodeSent,
                    )
                }
                startCountdown()
            } catch (e: ApiException) {
                _state.update {
                    it.copy(
                        loading = false,
                        errorMessage = e.message,
                        errorRes = if (e.message.isNullOrBlank()) {
                            e.messageRes.takeIf { it != 0 } ?: R.string.msg_requestFailed
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    private fun validatePhone(phone: String): Boolean {
        val errorRes = when {
            phone.isEmpty() -> R.string.enterTips_phoneNumber_empty
            phone.length != PHONE_LENGTH -> R.string.enterTips_phoneNumber_11
            !PHONE_REGEX.matches(phone) -> R.string.enterTips_phoneNumber_incorrect
            else -> null
        }
        _state.update { it.copy(errorRes = errorRes) }
        return errorRes == null
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (remaining in countdownSeconds downTo 1) {
                _state.update { it.copy(countdown = remaining) }
                delay(1000)
            }
            _state.update { it.copy(countdown = 0) }
        }
    }

    private companion object {
        const val DEFAULT_COUNTDOWN_SECONDS = 60

        // 与服务端 SmsSendRequest 的校验规则保持一致：1 开头、第二位 3-9
        val PHONE_REGEX = "^1[3-9]\\d{9}$".toRegex()
    }
}

/**
 * 一次性提示：发送成功、开发环境回显验证码、登录成功。
 */
sealed interface LoginMessage {
    data object CodeSent : LoginMessage
    data class DebugCode(val code: String) : LoginMessage
    data object LoginSuccess : LoginMessage
}

/** 把一次性提示转成当前语言的文案，两个登录步骤共用 */
@Composable
internal fun loginMessageText(message: LoginMessage?): String? = when (message) {
    null -> null
    LoginMessage.CodeSent -> stringResource(R.string.txt_sent)
    is LoginMessage.DebugCode -> stringResource(R.string.msg_debugCode, message.code)
    LoginMessage.LoginSuccess -> stringResource(R.string.tips_loginSuccessfully)
}
