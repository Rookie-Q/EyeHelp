package com.qjh.eyehelp.server.admin

import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.PageResponse
import com.qjh.eyehelp.server.domain.appointment.Appointment
import com.qjh.eyehelp.server.domain.appointment.AppointmentRepository
import com.qjh.eyehelp.server.domain.appointment.AppointmentStatus
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class AdminUserRow(
    val id: Long,
    val phone: String,
    val name: String?,
    val age: Int?,
    val sex: String?,
    val status: String,
    val unitIds: List<Long>,
    val createdAt: Instant,
)

data class AdminAppointmentRow(
    val id: Long,
    val userId: Long,
    val userName: String?,
    val userPhone: String?,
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
@RequestMapping("/api/v1/admin")
@Transactional(readOnly = true)
class AdminQueryController(
    private val userRepository: UserRepository,
    private val appointmentRepository: AppointmentRepository,
) {

    @GetMapping("/users")
    fun users(
        @RequestParam(required = false) keyword: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<AdminUserRow>> {
        val pageable = pageRequest(page, size, Sort.by(Sort.Direction.DESC, "id"))
        val trimmed = keyword?.trim().orEmpty()
        val result = if (trimmed.isEmpty()) {
            userRepository.findAll(pageable)
        } else {
            userRepository.findByPhoneContainingOrNameContaining(trimmed, trimmed, pageable)
        }
        return ApiResponse.ok(PageResponse.from(result) { it.toRow() })
    }

    @GetMapping("/appointments")
    fun appointments(
        @RequestParam(required = false) status: AppointmentStatus?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<AdminAppointmentRow>> {
        val pageable = pageRequest(page, size, Sort.by(Sort.Direction.DESC, "scheduledAt"))
        val result = if (status == null) {
            appointmentRepository.findAll(pageable)
        } else {
            appointmentRepository.findByStatus(status, pageable)
        }
        val users = userRepository.findAllById(result.content.map { it.userId }.toSet())
            .associateBy { requireNotNull(it.id) }
        return ApiResponse.ok(PageResponse.from(result) { it.toRow(users[it.userId]) })
    }

    private fun pageRequest(page: Int, size: Int, sort: Sort): Pageable =
        PageRequest.of(page.coerceAtLeast(0), size.coerceIn(1, 100), sort)

    private fun User.toRow(): AdminUserRow =
        AdminUserRow(
            id = requireNotNull(id),
            phone = phone,
            name = name,
            age = age?.toInt(),
            sex = sex?.name,
            status = status,
            unitIds = unitIds.toList(),
            createdAt = createdAt,
        )

    private fun Appointment.toRow(user: User?): AdminAppointmentRow =
        AdminAppointmentRow(
            id = requireNotNull(id),
            userId = userId,
            userName = user?.name,
            userPhone = user?.phone,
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
