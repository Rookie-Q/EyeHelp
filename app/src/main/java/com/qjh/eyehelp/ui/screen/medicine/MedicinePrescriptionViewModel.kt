package com.qjh.eyehelp.ui.screen.medicine

import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.data.remote.PrescriptionDto
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 中药配伍：推荐 / 其他配伍列表 + 健康自评提示弹窗。
 */
class MedicinePrescriptionViewModel(
    private val contentRepository: ContentRepository = AppRepositories.content,
    private val assessmentRepository: HealthAssessmentRepository = AppRepositories.healthAssessment,
) : BaseViewModel() {

    /** 自评提示：已有等级时询问是否更改，未自评时要求先完成自评。 */
    enum class Prompt { CONFIRM_LEVEL, REQUIRED }

    data class UiState(
        val recommended: List<PrescriptionDto> = emptyList(),
        val others: List<PrescriptionDto> = emptyList(),
        val prompt: Prompt? = null,
        val level: String = "",
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        loadPrescriptions()
        checkSelfAssessment()
    }

    /** 服务端按 id 顺序返回配伍，前 5 条作为推荐，其余作为其他配伍。 */
    private fun loadPrescriptions() {
        launchRequest(showLoading = false) {
            val prescriptions = contentRepository.prescriptions()
            _state.update {
                it.copy(
                    recommended = prescriptions.take(RECOMMENDED_SIZE),
                    others = prescriptions.drop(RECOMMENDED_SIZE),
                )
            }
        }
    }

    /** 自评等级以服务端最近一次结果为准；接口失败时按未自评处理，与旧版一致。 */
    private fun checkSelfAssessment() {
        viewModelScope.launch {
            val status = try {
                assessmentRepository.latest()
            } catch (_: ApiException) {
                null
            }
            val assessedLevel = status?.level.orEmpty()
            if (status?.assessed == true) {
                _state.update {
                    it.copy(prompt = Prompt.CONFIRM_LEVEL, level = assessedLevel)
                }
            } else {
                _state.update { it.copy(prompt = Prompt.REQUIRED) }
            }
        }
    }

    fun dismissPrompt() {
        _state.update { it.copy(prompt = null) }
    }

    private companion object {
        const val RECOMMENDED_SIZE = 5
    }
}
