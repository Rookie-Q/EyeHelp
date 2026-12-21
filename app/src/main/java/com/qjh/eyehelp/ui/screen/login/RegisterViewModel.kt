package com.qjh.eyehelp.ui.screen.login

import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 资料补全页状态：只负责校验姓名/年龄并提交注册，
 * 手机号与验证码已在登录流程中完成，这里仅凭注册令牌建账号。
 */
class RegisterViewModel(
    private val authRepository: AuthRepository = AppRepositories.auth,
) : BaseViewModel() {

    data class UiState(
        val loading: Boolean = false,
        val message: RegisterMessage? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** 登录页验证码通过后带过来的注册令牌 */
    private var registrationToken: String? = null

    fun setRegistrationToken(token: String?) {
        registrationToken = token
    }

    /** 提交资料完成注册，成功后服务端直接签发令牌并写入本地会话 */
    fun register(name: String, age: Int?, sex: String) {
        if (_state.value.loading) {
            return
        }
        val token = registrationToken
        if (token.isNullOrEmpty()) {
            setErrorRes(R.string.txt_registerFailed)
            return
        }
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            setErrorRes(R.string.enterTips_name_empty)
            return
        }
        if (age == null || age !in MIN_AGE..MAX_AGE) {
            setErrorRes(R.string.enterTips_age_invalid)
            return
        }
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                authRepository.register(token, trimmedName, age, sex)
                _state.update { it.copy(message = RegisterMessage.RegisterSuccess) }
            } catch (e: ApiException) {
                setError(e)
            } finally {
                _state.update { it.copy(loading = false) }
            }
        }
    }

    /** 一次性提示展示后清除 */
    fun onMessageShown() {
        _state.update { it.copy(message = null) }
    }

    private companion object {
        const val MIN_AGE = 1
        const val MAX_AGE = 120
    }
}

/**
 * 一次性提示：资料补全并注册成功。
 */
sealed interface RegisterMessage {
    data object RegisterSuccess : RegisterMessage
}
