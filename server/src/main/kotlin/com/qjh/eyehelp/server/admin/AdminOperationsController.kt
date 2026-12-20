package com.qjh.eyehelp.server.admin

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.NotFoundException
import com.qjh.eyehelp.server.common.PageResponse
import com.qjh.eyehelp.server.domain.appointment.Appointment
import com.qjh.eyehelp.server.domain.appointment.AppointmentRepository
import com.qjh.eyehelp.server.domain.appointment.AppointmentStatus
import com.qjh.eyehelp.server.domain.feedback.Feedback
import com.qjh.eyehelp.server.domain.feedback.FeedbackRepository
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class AdminAppointmentStatusRequest(
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    @field:Size(max = 200) val cancelReason: String? = null,
)

data class AdminFeedbackRow(
    val id: Long,
    val userId: Long,
    val userName: String?,
    val userPhone: String?,
    val type: String,
    val content: String,
    val status: String,
    val reply: String?,
    val handledBy: Long?,
    val handledAt: Instant?,
    val createdAt: Instant,
)

data class AdminFeedbackReplyRequest(
    @field:NotBlank @field:Size(max = 1000, message = "回复长度为 1-1000 字")
    val reply: String = "",
)

/**
 * 管理端业务闭环：预约状态流转与用户反馈处理。
 */
@RestController
@RequestMapping("/api/v1/admin")
@Transactional(readOnly = true)
@Validated
class AdminOperationsController(
    private val appointmentRepository: AppointmentRepository,
    private val feedbackRepository: FeedbackRepository,
    private val userRepository: UserRepository,
) {

    @PatchMapping("/appointments/{id}/status")
    @Transactional
    fun updateAppointmentStatus(
        @PathVariable id: Long,
        @Valid @RequestBody request: AdminAppointmentStatusRequest,
    ): ApiResponse<AdminAppointmentRow> {
        val appointment = appointmentRepository.findById(id)
            .orElseThrow { NotFoundException("预约不存在") }

        val current = appointment.status
        val allowed = when (current) {
            AppointmentStatus.PENDING ->
                setOf(AppointmentStatus.CONFIRMED, AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED)
            AppointmentStatus.CONFIRMED ->
                setOf(AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED)
            else -> emptySet()
        }
        require(request.status in allowed) {
            "预约状态不能从 $current 变更为 ${request.status}"
        }

        appointment.status = request.status
        appointment.cancelReason = if (request.status == AppointmentStatus.CANCELLED) {
            request.cancelReason?.trim()?.takeIf { it.isNotEmpty() }
        } else {
            null
        }
        appointment.updatedAt = Instant.now()
        val saved = appointmentRepository.save(appointment)
        val user = userRepository.findById(saved.userId).orElse(null)
        return ApiResponse.ok(saved.toRow(user))
    }

    @GetMapping("/feedback")
    fun feedback(
        @RequestParam(required = false) status: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<AdminFeedbackRow>> {
        val pageable = PageRequest.of(
            page.coerceAtLeast(0),
            size.coerceIn(1, 100),
            Sort.by(Sort.Direction.DESC, "createdAt"),
        )
        val trimmed = status?.trim().orEmpty()
        val result = if (trimmed.isEmpty()) {
            feedbackRepository.findAll(pageable)
        } else {
            feedbackRepository.findByStatus(trimmed, pageable)
        }
        val users = userRepository.findAllById(result.content.map { it.userId }.toSet())
            .associateBy { requireNotNull(it.id) }
        return ApiResponse.ok(PageResponse.from(result) { it.toRow(users[it.userId]) })
    }

    @PostMapping("/feedback/{id}/reply")
    @Transactional
    fun replyFeedback(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
        @Valid @RequestBody request: AdminFeedbackReplyRequest,
    ): ApiResponse<AdminFeedbackRow> {
        val feedback = feedbackRepository.findById(id)
            .orElseThrow { NotFoundException("反馈不存在") }

        feedback.reply = request.reply.trim()
        feedback.status = "REPLIED"
        feedback.handledBy = Actors.requireAdminId(jwt.subject)
        feedback.handledAt = Instant.now()
        val saved = feedbackRepository.save(feedback)
        val user = userRepository.findById(saved.userId).orElse(null)
        return ApiResponse.ok(saved.toRow(user))
    }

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

    private fun Feedback.toRow(user: User?): AdminFeedbackRow =
        AdminFeedbackRow(
            id = requireNotNull(id),
            userId = userId,
            userName = user?.name,
            userPhone = user?.phone,
            type = type,
            content = content,
            status = status,
            reply = reply,
            handledBy = handledBy,
            handledAt = handledAt,
            createdAt = createdAt,
        )
}
