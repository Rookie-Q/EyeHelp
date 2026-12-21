package com.qjh.eyehelp.ui.screen.setting

import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 系统设置：退出登录时撤销服务端刷新令牌，失败也继续回登录页。
 */
class SystemSettingViewModel(
    private val repository: AuthRepository = AppRepositories.auth,
) : BaseViewModel() {

    data class UiState(
        val loggingOut: Boolean = false,
        val loggedOut: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun logout() {
        if (_state.value.loggingOut) {
            return
        }
        _state.update { it.copy(loggingOut = true) }
        launchRequest(showLoading = false) {
            try {
                repository.logout()
            } catch (e: ApiException) {
                // 令牌已失效时依旧清理本地会话
            } finally {
                _state.update { it.copy(loggingOut = false, loggedOut = true) }
            }
        }
    }
}
