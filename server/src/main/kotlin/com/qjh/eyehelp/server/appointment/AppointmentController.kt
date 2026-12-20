package com.qjh.eyehelp.server.appointment

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.NotFoundException
import com.qjh.eyehelp.server.domain.appointment.Appointment
import com.qjh.eyehelp.server.domain.appointment.AppointmentRepository
import com.qjh.eyehelp.server.domain.appointment.AppointmentStatus
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class AppointmentCreateRequest(
    @field:NotBlank @field:Size(max = 120) val location: String = "",
    @field:NotBlank @field:Size(max = 120) val hospital: String = "",
    @field:NotBlank @field:Size(max = 60) val physician: String = "",
    @field:NotBlank @field:Size(max = 40) val type: String = "",
    @field:NotBlank @field:Size(max = 30) val contactNumber: String = "",
    @field:NotBlank @field:Size(max = 40) val familyMember: String = "",
    @field:NotNull val scheduledAt: Instant? = null,
    @field:Size(max = 500) val note: String? = null,
)

data class AppointmentView(
    val id: Long,
    val location: String,
    val hospital: String,
    val physician: String,
    val type: String,
    val contactNumber: String,
    val familyMember: String,
    val note: String?,
    val scheduledAt: Instant,
    val status: AppointmentStatus,
    val createdAt: Instant,
)

@RestController
@RequestMapping("/api/v1/appointments")
@Transactional(readOnly = true)
class AppointmentController(
    private val appointmentRepository: AppointmentRepository,
) {

    @GetMapping
    fun list(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) status: AppointmentStatus?,
    ): ApiResponse<List<AppointmentView>> {
        val userId = Actors.requireUserId(jwt.subject)
        val appointments = if (status == null) {
            appointmentRepository.findByUserIdOrderByScheduledAtDesc(userId)
        } else {
            appointmentRepository.findByUserIdAndStatusOrderByScheduledAtDesc(userId, status)
        }
        return ApiResponse.ok(appointments.map { it.toView() })
    }

    /**
     * 相同 Idempotency-Key 重复提交时返回首次创建的预约，避免重复下单。
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun create(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestHeader(value = "Idempotency-Key", required = false) idempotencyKey: String?,
        @Valid @RequestBody request: AppointmentCreateRequest,
    ): ApiResponse<AppointmentView> {
        val userId = Actors.requireUserId(jwt.subject)
        val key = idempotencyKey?.trim()?.takeIf { it.isNotEmpty() }
        if (key != null) {
            appointmentRepository.findByUserIdAndIdempotencyKey(userId, key)
                ?.let { return ApiResponse.ok(it.toView()) }
        }

        val now = Instant.now()
        val appointment = Appointment(
            userId = userId,
            location = request.location.trim(),
            hospital = request.hospital.trim(),
            physician = request.physician.trim(),
            type = request.type.trim(),
            contactNumber = request.contactNumber.trim(),
            familyMember = request.familyMember.trim(),
            note = request.note,
            scheduledAt = requireNotNull(request.scheduledAt),
            status = AppointmentStatus.PENDING,
            idempotencyKey = key,
            createdAt = now,
            updatedAt = now,
        )
        return ApiResponse.ok(appointmentRepository.save(appointment).toView())
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    fun cancel(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
    ): ApiResponse<AppointmentView> {
        val userId = Actors.requireUserId(jwt.subject)
        val appointment = appointmentRepository.findById(id)
            .filter { it.userId == userId }
            .orElseThrow { NotFoundException("预约不存在") }

        when (appointment.status) {
            AppointmentStatus.COMPLETED -> throw IllegalArgumentException("已完成的预约无法取消")
            AppointmentStatus.CANCELLED -> return ApiResponse.ok(appointment.toView())
            else -> {
                appointment.status = AppointmentStatus.CANCELLED
                appointment.updatedAt = Instant.now()
                appointmentRepository.save(appointment)
            }
        }
        return ApiResponse.ok(appointment.toView())
    }

    private fun Appointment.toView(): AppointmentView =
        AppointmentView(
            id = requireNotNull(id),
            location = location,
            hospital = hospital,
            physician = physician,
            type = type,
            contactNumber = contactNumber,
            familyMember = familyMember,
            note = note,
            scheduledAt = scheduledAt,
            status = status,
            createdAt = createdAt,
        )
}
