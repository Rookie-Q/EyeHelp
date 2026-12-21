package com.qjh.eyehelp.ui.screen.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.ApiClient
import com.qjh.eyehelp.data.remote.ApiException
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
 * 验证码登录页状态：输入合法性、发送倒计时与登录结果都在这里收敛，
 * 界面只负责渲染与转发用户操作。
 */
class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val countdownSeconds: Int = DEFAULT_COUNTDOWN_SECONDS,
) : ViewModel() {

    data class UiState(
        val phone: String = "",
        val code: String = "",
        val loading: Boolean = false,
        val countdown: Int = 0,
        @StringRes val errorRes: Int? = null,
        val errorMessage: String? = null,
        val message: LoginMessage? = null,
        val navigateHome: Boolean = false,
        val showRegisterPrompt: Boolean = false,
        val registrationToken: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var countdownJob: Job? = null

    fun onPhoneChange(input: String) {
        val digits = input.filter { it.isDigit() }.take(PHONE_LENGTH)
        _state.update { it.copy(phone = digits, errorRes = null, errorMessage = null) }
    }

    fun onCodeChange(input: String) {
        val digits = input.filter { it.isDigit() }.take(CODE_LENGTH)
        _state.update { it.copy(code = digits, errorRes = null, errorMessage = null) }
    }

    fun sendCode() {
        val current = _state.value
        if (current.loading || current.countdown > 0 || !validatePhone(current.phone)) {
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
                        code = debugCode ?: it.code,
                        message = debugCode?.let { code -> LoginMessage.DebugCode(code) }
                            ?: LoginMessage.CodeSent,
                    )
                }
                startCountdown()
            } catch (e: ApiException) {
                // 服务端给了具体消息就展示它，否则回退到本地资源，界面按当前语言渲染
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

    fun login() {
        val current = _state.value
        if (current.loading) {
            return
        }
        if (current.code.isEmpty()) {
            _state.update { it.copy(errorRes = R.string.enterTips_captcha_empty) }
            return
        }
        if (!validatePhone(current.phone)) {
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, errorRes = null, errorMessage = null) }
            try {
                val result = authRepository.verifySms(current.phone, current.code, SmsPurpose.LOGIN)
                val token = result.token
                if (result.registrationRequired || token == null) {
                    _state.update {
                        it.copy(
                            loading = false,
                            showRegisterPrompt = true,
                            registrationToken = result.registrationToken,
                        )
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
                // 服务端给了具体消息就展示它，否则回退到本地资源，界面按当前语言渲染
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

    fun onMessageShown() {
        _state.update { it.copy(message = null) }
    }

    fun dismissRegisterPrompt() {
        _state.update { it.copy(showRegisterPrompt = false) }
    }

    fun clearCode() {
        _state.update { it.copy(code = "") }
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
        const val PHONE_LENGTH = 11
        const val CODE_LENGTH = 6
        const val DEFAULT_COUNTDOWN_SECONDS = 60

        // 与旧版 SyntaxCheckUtils 保持一致：1 开头、第二位为 3/5/8 的大陆手机号
        val PHONE_REGEX = "[1][358]\\d{9}".toRegex()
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
