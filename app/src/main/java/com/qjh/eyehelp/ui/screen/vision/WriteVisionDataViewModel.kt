package com.qjh.eyehelp.ui.screen.vision

import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.VisionRecordCreateBody
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant

/**
 * 填写视力数据：负责必填校验、提交与保存成功事件。
 */
class WriteVisionDataViewModel(
    private val repository: VisionRecordRepository = AppRepositories.visionRecord,
) : BaseViewModel() {

    data class UiState(
        val submitting: Boolean = false,
        val saved: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** 保存提示展示后清除，避免重复触发。 */
    fun consumeSaved() {
        _state.update { it.copy(saved = false) }
    }

    /** 参数均为界面解析结果，裸眼视力必填，其余留空表示未填写。 */
    fun submit(
        visualAcuityLeft: Double?,
        visualAcuityRight: Double?,
        correctedVisionLeft: Double? = null,
        correctedVisionRight: Double? = null,
        axialLengthLeft: Double? = null,
        axialLengthRight: Double? = null,
        intraocularPressureLeft: Double? = null,
        intraocularPressureRight: Double? = null,
    ) {
        if (_state.value.submitting) {
            return
        }
        if (visualAcuityLeft == null || visualAcuityRight == null) {
            setErrorRes(R.string.enterTips_visualAcuity_empty)
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                repository.create(
                    VisionRecordCreateBody(
                        measuredAt = Instant.now().toString(),
                        visualAcuityLeft = visualAcuityLeft,
                        visualAcuityRight = visualAcuityRight,
                        correctedVisionLeft = correctedVisionLeft,
                        correctedVisionRight = correctedVisionRight,
                        axialLengthLeft = axialLengthLeft,
                        axialLengthRight = axialLengthRight,
                        intraocularPressureLeft = intraocularPressureLeft,
                        intraocularPressureRight = intraocularPressureRight,
                        source = "MANUAL",
                    ),
                )
                _state.update { it.copy(saved = true) }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }
}
