package com.qjh.eyehelp.ui.screen.standard

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.VisionStandardTableDto
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 学龄前婴幼儿视力发育标准：服务端按 code 返回的两张表格。
 */
class VisionStandard1ViewModel(
    private val repository: ContentRepository = AppRepositories.content,
) : BaseViewModel() {

    data class UiState(
        val visionDevelopment: VisionStandardTableDto? = null,
        val physiologicalDiopter: VisionStandardTableDto? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest(showLoading = false) {
            val tables = repository.visionStandardTables().associateBy { it.code }
            _state.value = UiState(
                visionDevelopment = tables[CODE_VISION_DEVELOPMENT],
                physiologicalDiopter = tables[CODE_PHYSIOLOGICAL_DIOPTER],
            )
        }
    }

    private companion object {
        const val CODE_VISION_DEVELOPMENT = "VISION_DEVELOPMENT"
        const val CODE_PHYSIOLOGICAL_DIOPTER = "PHYSIOLOGICAL_DIOPTER"
    }
}
