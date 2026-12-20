package com.qjh.eyehelp.data.remote

import java.util.UUID

/**
 * 预约接口：列表、幂等创建与取消。
 */
class AppointmentRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun list(status: String? = null): List<AppointmentDto> =
        apiCall { api.appointments(status) }

    suspend fun create(body: AppointmentCreateBody): AppointmentDto =
        apiCall { api.createAppointment(UUID.randomUUID().toString(), body) }

    suspend fun cancel(appointmentId: Long): AppointmentDto =
        apiCall { api.cancelAppointment(appointmentId) }
}
