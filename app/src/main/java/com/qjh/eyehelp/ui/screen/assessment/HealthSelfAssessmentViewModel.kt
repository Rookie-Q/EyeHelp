package com.qjh.eyehelp.ui.screen.assessment

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.HealthAnswerBody
import com.qjh.eyehelp.data.remote.HealthAssessmentDto
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 健康自评：答案提交与服务端计分结果，题目文案仍由界面维护。
 */
class HealthSelfAssessmentViewModel(
    private val repository: HealthAssessmentRepository = AppRepositories.healthAssessment,
) : BaseViewModel() {

    data class UiState(
        val submitting: Boolean = false,
        val result: HealthAssessmentDto? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun submit(answers: List<HealthAnswerBody>) {
        if (_state.value.submitting || answers.isEmpty()) {
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                val result = repository.submit(answers)
                _state.update { it.copy(result = result) }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }

    /** 结果弹窗展示后清除，便于“重新测评”。 */
    fun consumeResult() {
        _state.update { it.copy(result = null) }
    }
}
