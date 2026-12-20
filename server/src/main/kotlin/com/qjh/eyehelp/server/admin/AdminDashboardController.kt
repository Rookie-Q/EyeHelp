package com.qjh.eyehelp.server.admin

import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.appointment.Appointment
import com.qjh.eyehelp.server.domain.appointment.AppointmentRepository
import com.qjh.eyehelp.server.domain.appointment.AppointmentStatus
import com.qjh.eyehelp.server.domain.feedback.FeedbackRepository
import com.qjh.eyehelp.server.domain.user.UserRepository
import com.qjh.eyehelp.server.domain.vision.VisionRecordRepository
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class AdminDashboardRecent(
    val id: Long,
    val userName: String?,
    val hospital: String,
    val scheduledAt: Instant,
    val status: AppointmentStatus,
)

data class AdminDashboardSummary(
    val userCount: Long,
    val pendingAppointments: Long,
    val todayVisionRecords: Long,
    val openFeedback: Long,
    val recentAppointments: List<AdminDashboardRecent>,
)

/**
 * 管理端仪表盘：真实统计与最近预约。
 */
@RestController
@RequestMapping("/api/v1/admin")
@Transactional(readOnly = true)
class AdminDashboardController(
    private val userRepository: UserRepository,
    private val appointmentRepository: AppointmentRepository,
    private val visionRecordRepository: VisionRecordRepository,
    private val feedbackRepository: FeedbackRepository,
) {

    @GetMapping("/dashboard")
    fun dashboard(): ApiResponse<AdminDashboardSummary> {
        val todayStart = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
        val recent = appointmentRepository.findTop5ByOrderByCreatedAtDesc()
        val users = userRepository.findAllById(recent.map { it.userId }.toSet())
            .associateBy { requireNotNull(it.id) }

        return ApiResponse.ok(
            AdminDashboardSummary(
                userCount = userRepository.count(),
                pendingAppointments = appointmentRepository.countByStatus(AppointmentStatus.PENDING),
                todayVisionRecords = visionRecordRepository.countByCreatedAtGreaterThanEqual(todayStart),
                openFeedback = feedbackRepository.countByStatus("OPEN"),
                recentAppointments = recent.map { it.toRecent(users[it.userId]?.name) },
            ),
        )
    }

    private fun Appointment.toRecent(userName: String?): AdminDashboardRecent =
        AdminDashboardRecent(
            id = requireNotNull(id),
            userName = userName,
            hospital = hospital,
            scheduledAt = scheduledAt,
            status = status,
        )
}
