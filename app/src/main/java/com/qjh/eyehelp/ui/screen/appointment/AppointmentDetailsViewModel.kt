package com.qjh.eyehelp.ui.screen.appointment

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 预约详情：取消预约并回传最新状态。
 */
class AppointmentDetailsViewModel(
    private val repository: AppointmentRepository = AppRepositories.appointment,
) : BaseViewModel() {

    data class UiState(
        val status: String? = null,
        val cancelling: Boolean = false,
        val cancelled: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun cancel(remoteId: Long) {
        if (remoteId <= 0L || _state.value.cancelling) {
            return
        }
        _state.update { it.copy(cancelling = true) }
        launchRequest(showLoading = false) {
            try {
                val updated = repository.cancel(remoteId)
                _state.update { it.copy(status = updated.status, cancelled = true) }
            } finally {
                _state.update { it.copy(cancelling = false) }
            }
        }
    }

    /** 取消成功提示展示后清除。 */
    fun consumeCancelled() {
        _state.update { it.copy(cancelled = false) }
    }
}
