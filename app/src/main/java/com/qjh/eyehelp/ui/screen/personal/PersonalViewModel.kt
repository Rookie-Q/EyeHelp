package com.qjh.eyehelp.ui.screen.personal

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 个人中心：资料读取与头像上传，界面只负责展示与调起系统选图。
 */
class PersonalViewModel(
    private val repository: AuthRepository = AppRepositories.auth,
) : BaseViewModel() {

    data class UiState(
        val name: String = "",
        val phone: String = "",
        val avatarUrl: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest {
            val profile = repository.me()
            _state.update {
                it.copy(
                    name = profile.name.orEmpty(),
                    phone = maskPhone(profile.phone),
                    avatarUrl = profile.avatarUrl,
                )
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray, mimeType: String) {
        launchRequest {
            val profile = repository.uploadAvatar(bytes, AVATAR_FILE_NAME, mimeType)
            _state.update { it.copy(avatarUrl = profile.avatarUrl) }
        }
    }

    private fun maskPhone(phone: String): String =
        if (phone.length >= 11) {
            phone.substring(0 until 3) + "****" + phone.substring(7 until 11)
        } else {
            phone
        }

    private companion object {
        const val AVATAR_FILE_NAME = "avatar"
    }
}
