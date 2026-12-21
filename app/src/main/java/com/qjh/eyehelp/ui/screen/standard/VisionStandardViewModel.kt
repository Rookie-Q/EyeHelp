package com.qjh.eyehelp.ui.screen.standard

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.VisionStandardDto
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 视力标准首页：两条发育标准入口 + 服务端维护的标准参考文本。
 */
class VisionStandardViewModel(
    private val repository: ContentRepository = AppRepositories.content,
) : BaseViewModel() {

    data class UiState(
        val standards: List<VisionStandardDto> = emptyList(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest(showLoading = false) {
            val standards = repository.visionStandards()
            _state.update { it.copy(standards = standards) }
        }
    }
}
