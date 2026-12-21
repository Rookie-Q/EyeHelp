package com.qjh.eyehelp.ui.screen.prediction

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.MyopiaPredictionDto
import com.qjh.eyehelp.data.remote.MyopiaPredictionRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 近视预测：条件提交与服务端返回的预测结果。
 */
class MyopiaPredictionViewModel(
    private val repository: MyopiaPredictionRepository = AppRepositories.myopiaPrediction,
) : BaseViewModel() {

    data class UiState(
        val predicting: Boolean = false,
        val prediction: MyopiaPredictionDto? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun predict(initialAge: Int, initialDegree: Int, intervention: String, habitLevel: String) {
        if (_state.value.predicting) {
            return
        }
        _state.update { it.copy(predicting = true) }
        launchRequest(showLoading = false) {
            try {
                val prediction = repository.predict(
                    initialAge = initialAge,
                    initialDegree = initialDegree,
                    intervention = intervention,
                    habitLevel = habitLevel,
                )
                _state.update { it.copy(prediction = prediction) }
            } finally {
                _state.update { it.copy(predicting = false) }
            }
        }
    }

    /** 结果页打开后清除，避免返回本页时重复跳转。 */
    fun consumePrediction() {
        _state.update { it.copy(prediction = null) }
    }
}
