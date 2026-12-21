package com.qjh.eyehelp.ui.screen.appointment

import com.qjh.eyehelp.bean.Appointment
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AppointmentDto
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 预约问诊：四个状态标签页共享同一份数据与预约类型，
 * 服务端 DTO 在 ViewModel 里转换成界面模型，界面只负责过滤与渲染。
 */
class AppointmentViewModel(
    private val repository: AppointmentRepository = AppRepositories.appointment,
) : BaseViewModel() {

    data class UiState(
        val type: String = TYPE_CHECK,
        val appointments: List<Appointment> = emptyList(),
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setType(type: String) {
        if (type != TYPE_CHECK && type != TYPE_TRAIN) {
            return
        }
        _state.update { it.copy(type = type) }
    }

    fun refresh() {
        launchRequest {
            try {
                val appointments = repository.list().map { it.toUiModel() }
                _state.update { it.copy(appointments = appointments, loaded = true) }
            } catch (e: ApiException) {
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }

    private fun AppointmentDto.toUiModel(): Appointment = Appointment(
        location = location,
        hospital = hospital,
        physician = physician,
        type = type,
        contactNumber = contactNumber,
        familyMember = familyMember,
        note = note.orEmpty(),
        time = formatTime(scheduledAt),
        state = when (status) {
            "PENDING" -> STATE_PROCESSING
            "CONFIRMED" -> STATE_CONFIRMED
            "CANCELLED" -> STATE_CANCELLED
            else -> STATE_COMPLETED
        },
        submitTime = formatTime(createdAt),
        remoteId = id,
    )

    /** 服务端时间是 ISO 字符串，统一格式化成“yyyy-MM-dd HH:mm:ss” */
    private fun formatTime(raw: String): String =
        runCatching { TIME_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

    companion object {
        const val TYPE_CHECK = "检查预约"
        const val TYPE_TRAIN = "训练预约"

        const val STATE_PROCESSING = "processing"
        const val STATE_CONFIRMED = "confirmed"
        const val STATE_CANCELLED = "cancelled"
        const val STATE_COMPLETED = "completed"

        private val TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())
    }
}
