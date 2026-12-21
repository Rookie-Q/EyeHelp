package com.qjh.eyehelp.ui.screen.login

import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.data.remote.SmsPurpose
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 注册页状态：手机号校验、验证码发送倒计时、注册请求与结果收敛在这里，
 * Activity 只负责渲染与转发用户输入。
 */
class RegisterViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val countdownSeconds: Int = DEFAULT_COUNTDOWN_SECONDS,
) : BaseViewModel() {

    data class UiState(
        val loading: Boolean = false,
        val countdown: Int = 0,
        val codeSent: Boolean = false,
        val message: RegisterMessage? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** 登录页校验过验证码后带过来的注册令牌，非空时无需再填验证码 */
    private var registrationToken: String? = null
    private var countdownJob: Job? = null

    fun setRegistrationToken(token: String?) {
        registrationToken = token
    }

    /** 发送注册验证码 */
    fun sendCode(phone: String) {
        val current = _state.value
        if (current.loading || current.countdown > 0) {
            return
        }
        if (!validatePhone(phone)) {
            return
        }
        _state.update { it.copy(loading = true) }
        launchRequest(showLoading = false) {
            try {
                val result = authRepository.sendSms(phone, SmsPurpose.REGISTER)
                _state.update {
                    it.copy(
                        codeSent = true,
                        message = result.debugCode
                            ?.let { code -> RegisterMessage.DebugCode(code) }
                            ?: RegisterMessage.CodeSent,
                    )
                }
                startCountdown()
            } finally {
                _state.update { it.copy(loading = false) }
            }
        }
    }

    /** 提交注册 */
    fun register(phone: String, code: String, name: String, ageText: String) {
        if (_state.value.loading) {
            return
        }
        val trimmedName = name.trim()
        // 从登录页带注册令牌进入时验证码已校验过
        if (registrationToken == null && code.isBlank()) {
            setErrorRes(R.string.enterTips_captcha_empty)
            return
        }
        if (trimmedName.isEmpty()) {
            setErrorRes(R.string.enterTips_name_empty)
            return
        }
        val ageInput = ageText.trim().toIntOrNull()
        if (ageInput == null || ageInput !in MIN_AGE..MAX_AGE) {
            setErrorRes(R.string.enterTips_age_invalid)
            return
        }
        val age = ageInput
        if (!validatePhone(phone)) {
            return
        }
        _state.update { it.copy(loading = true) }
        launchRequest(showLoading = false) {
            try {
                val token = registrationToken
                    ?: authRepository.verifySms(phone, code, SmsPurpose.REGISTER).registrationToken
                    ?: run {
                        setErrorRes(R.string.txt_registerFailed)
                        return@launchRequest
                    }
                authRepository.register(token, trimmedName, age, "UNKNOWN")
                _state.update { it.copy(message = RegisterMessage.RegisterSuccess) }
            } finally {
                _state.update { it.copy(loading = false) }
            }
        }
    }

    /** 一次性提示展示后清除 */
    fun onMessageShown() {
        _state.update { it.copy(message = null) }
    }

    private fun validatePhone(phone: String): Boolean {
        val errorRes = when {
            phone.isEmpty() -> R.string.enterTips_phoneNumber_empty
            phone.length != PHONE_LENGTH -> R.string.enterTips_phoneNumber_11
            !PHONE_REGEX.matches(phone) -> R.string.enterTips_phoneNumber_incorrect
            else -> null
        }
        if (errorRes != null) {
            setErrorRes(errorRes)
        }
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
        const val DEFAULT_COUNTDOWN_SECONDS = 60
        const val MIN_AGE = 1
        const val MAX_AGE = 120

        // 与旧版 SyntaxCheckUtils 保持一致：1 开头、第二位为 3/5/8 的大陆手机号
        val PHONE_REGEX = "[1][358]\\d{9}".toRegex()
    }
}

/**
 * 一次性提示：验证码已发送、开发环境回显验证码、注册成功。
 */
sealed interface RegisterMessage {
    data object CodeSent : RegisterMessage
    data class DebugCode(val code: String) : RegisterMessage
    data object RegisterSuccess : RegisterMessage
}
