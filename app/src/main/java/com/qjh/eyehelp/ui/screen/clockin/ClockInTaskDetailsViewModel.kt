package com.qjh.eyehelp.ui.screen.clockin

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ClockInRecordCreateBody
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 打卡任务详情：提交当日打卡记录。
 */
class ClockInTaskDetailsViewModel(
    private val repository: ClockInRepository = AppRepositories.clockIn,
) : BaseViewModel() {

    data class UiState(
        val submitting: Boolean = false,
        val clockedIn: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun clockIn(taskId: Long, targetMinutes: Int) {
        if (_state.value.submitting || taskId <= 0L) {
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                repository.clockIn(taskId, ClockInRecordCreateBody(durationMinutes = targetMinutes))
                _state.update { it.copy(clockedIn = true) }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }
}
