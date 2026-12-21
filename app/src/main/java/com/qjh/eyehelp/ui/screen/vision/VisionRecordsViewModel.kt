package com.qjh.eyehelp.ui.screen.vision

import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 视力健康档案：分页拉取记录并维护空态，界面只负责列表渲染。
 */
class VisionRecordsViewModel(
    private val repository: VisionRecordRepository = AppRepositories.visionRecord,
) : BaseViewModel() {

    data class UiState(
        val records: List<VisionRecordDto> = emptyList(),
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest {
            try {
                val records = repository.listAll()
                _state.update { it.copy(records = records, loaded = true) }
            } catch (e: ApiException) {
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }
}
