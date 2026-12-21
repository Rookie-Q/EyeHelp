package com.qjh.eyehelp.ui.screen.appointment

import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AppointmentCreateBody
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 新建预约：负责界面时间转换、提交与提交中状态，界面只收集选择项。
 */
class AppointmentCreateViewModel(
    private val repository: AppointmentRepository = AppRepositories.appointment,
) : BaseViewModel() {

    /** 界面上已选择好的预约信息，时间为 "yyyy-MM-dd HH:mm:ss" 本地格式。 */
    data class Form(
        val location: String = "",
        val hospital: String = "",
        val physician: String = "",
        val type: String = "",
        val contactNumber: String = "",
        val familyMember: String = "",
        val scheduledAtLocal: String? = null,
        val note: String = "",
    )

    data class UiState(
        val submitting: Boolean = false,
        val submitted: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** 结果弹窗展示后清除，避免重复触发。 */
    fun consumeSubmitted() {
        _state.update { it.copy(submitted = false) }
    }

    fun submit(form: Form) {
        if (_state.value.submitting) {
            return
        }
        val scheduledAt = toIsoInstant(form.scheduledAtLocal)
        if (scheduledAt == null) {
            setErrorRes(R.string.txt_feedbackSubmit_failed)
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                repository.create(
                    AppointmentCreateBody(
                        location = form.location,
                        hospital = form.hospital,
                        physician = form.physician,
                        type = form.type,
                        contactNumber = form.contactNumber,
                        familyMember = form.familyMember,
                        scheduledAt = scheduledAt,
                        note = form.note.ifEmpty { null },
                    ),
                )
                _state.update { it.copy(submitted = true) }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }

    private companion object {
        val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        /** 界面本地时间转服务端需要的 ISO 时间，非法格式返回 null。 */
        fun toIsoInstant(localTime: String?): String? {
            if (localTime.isNullOrEmpty()) {
                return null
            }
            return runCatching {
                LocalDateTime.parse(localTime, TIME_FORMATTER)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toString()
            }.getOrNull()
        }
    }
}
