package com.qjh.eyehelp.server.clockin

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.NotFoundException
import com.qjh.eyehelp.server.domain.clockin.ClockInRecord
import com.qjh.eyehelp.server.domain.clockin.ClockInRecordRepository
import com.qjh.eyehelp.server.domain.clockin.ClockInTask
import com.qjh.eyehelp.server.domain.clockin.ClockInTaskRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class ClockInTaskView(
    val id: Long,
    val title: String,
    val description: String?,
    val targetMinutes: Int,
    val reminderTime: String?,
    val enabled: Boolean,
    val createdAt: Instant,
)

data class ClockInTaskCreateRequest(
    @field:NotBlank @field:Size(max = 120) val title: String = "",
    @field:Size(max = 500) val description: String? = null,
    @field:Min(1) @field:Max(600) val targetMinutes: Int = 10,
    @field:Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "提醒时间格式应为 HH:mm")
    val reminderTime: String? = null,
)

data class ClockInRecordCreateRequest(
    @field:Min(1) @field:Max(600) val durationMinutes: Int? = null,
    @field:Size(max = 200) val note: String? = null,
)

data class ClockInRecordView(
    val id: Long,
    val taskId: Long,
    val taskTitle: String,
    val durationMinutes: Int,
    val completedAt: Instant,
    val note: String?,
)

/**
 * 护眼打卡：任务维护与打卡记录。
 */
@RestController
@RequestMapping("/api/v1/clock-in")
@Transactional(readOnly = true)
@Validated
class ClockInController(
    private val clockInTaskRepository: ClockInTaskRepository,
    private val clockInRecordRepository: ClockInRecordRepository,
) {

    @GetMapping("/tasks")
    fun tasks(@AuthenticationPrincipal jwt: Jwt): ApiResponse<List<ClockInTaskView>> {
        val userId = Actors.requireUserId(jwt.subject)
        return ApiResponse.ok(
            clockInTaskRepository.findByUserIdOrderByCreatedAtAsc(userId).map { it.toView() },
        )
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun createTask(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: ClockInTaskCreateRequest,
    ): ApiResponse<ClockInTaskView> {
        val now = Instant.now()
        val task = clockInTaskRepository.save(
            ClockInTask(
                userId = Actors.requireUserId(jwt.subject),
                title = request.title.trim(),
                description = request.description?.trim()?.takeIf { it.isNotEmpty() },
                targetMinutes = request.targetMinutes,
                reminderTime = request.reminderTime,
                enabled = true,
                createdAt = now,
                updatedAt = now,
            ),
        )
        return ApiResponse.ok(task.toView())
    }

    @DeleteMapping("/tasks/{id}")
    @Transactional
    fun deleteTask(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
    ): ApiResponse<Map<String, Boolean>> {
        val userId = Actors.requireUserId(jwt.subject)
        val task = clockInTaskRepository.findById(id)
            .filter { it.userId == userId }
            .orElseThrow { NotFoundException("打卡任务不存在") }
        clockInTaskRepository.delete(task)
        return ApiResponse.ok(mapOf("deleted" to true))
    }

    @PostMapping("/tasks/{id}/records")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun clockIn(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
        @Valid @RequestBody(required = false) request: ClockInRecordCreateRequest?,
    ): ApiResponse<ClockInRecordView> {
        val userId = Actors.requireUserId(jwt.subject)
        val task = clockInTaskRepository.findById(id)
            .filter { it.userId == userId }
            .orElseThrow { NotFoundException("打卡任务不存在") }
        if (!task.enabled) {
            throw IllegalArgumentException("任务已停用")
        }

        val record = clockInRecordRepository.save(
            ClockInRecord(
                taskId = requireNotNull(task.id),
                userId = userId,
                durationMinutes = request?.durationMinutes ?: task.targetMinutes,
                completedAt = Instant.now(),
                note = request?.note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
        return ApiResponse.ok(record.toView(task.title))
    }

    @GetMapping("/records")
    fun records(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) from: Instant?,
        @RequestParam(required = false) to: Instant?,
    ): ApiResponse<List<ClockInRecordView>> {
        val userId = Actors.requireUserId(jwt.subject)
        val records = if (from != null && to != null) {
            clockInRecordRepository
                .findByUserIdAndCompletedAtBetweenOrderByCompletedAtDesc(userId, from, to)
        } else {
            clockInRecordRepository.findByUserIdOrderByCompletedAtDesc(userId)
        }
        if (records.isEmpty()) {
            return ApiResponse.ok(emptyList())
        }
        val titles = clockInTaskRepository.findAllById(records.map { it.taskId })
            .associate { requireNotNull(it.id) to it.title }
        return ApiResponse.ok(
            records.map { it.toView(titles[it.taskId] ?: "") },
        )
    }

    private fun ClockInTask.toView(): ClockInTaskView =
        ClockInTaskView(
            id = requireNotNull(id),
            title = title,
            description = description,
            targetMinutes = targetMinutes,
            reminderTime = reminderTime,
            enabled = enabled,
            createdAt = createdAt,
        )

    private fun ClockInRecord.toView(taskTitle: String): ClockInRecordView =
        ClockInRecordView(
            id = requireNotNull(id),
            taskId = taskId,
            taskTitle = taskTitle,
            durationMinutes = durationMinutes,
            completedAt = completedAt,
            note = note,
        )
}
