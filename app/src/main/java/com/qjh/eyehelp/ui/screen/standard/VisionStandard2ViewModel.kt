package com.qjh.eyehelp.ui.screen.standard

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.VisionStandardTableDto
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 儿童眼轴发育标准均值表：按 code 取用服务端维护的一张表格。
 */
class VisionStandard2ViewModel(
    private val repository: ContentRepository = AppRepositories.content,
) : BaseViewModel() {

    data class UiState(
        val ocularAxis: VisionStandardTableDto? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest(showLoading = false) {
            val table = repository.visionStandardTables()
                .firstOrNull { it.code == CODE_OCULAR_AXIS }
            _state.update { it.copy(ocularAxis = table) }
        }
    }

    private companion object {
        const val CODE_OCULAR_AXIS = "OCULAR_AXIS"
    }
}
