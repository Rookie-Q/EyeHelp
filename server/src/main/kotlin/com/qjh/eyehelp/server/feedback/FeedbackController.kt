package com.qjh.eyehelp.server.feedback

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.feedback.Feedback
import com.qjh.eyehelp.server.domain.feedback.FeedbackRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

enum class FeedbackType { SUGGESTION, COMPLAINT }

data class FeedbackCreateRequest(
    val type: FeedbackType = FeedbackType.SUGGESTION,
    @field:NotBlank @field:Size(min = 5, max = 1000, message = "反馈内容长度为 5-1000 字")
    val content: String = "",
)

data class FeedbackCreated(
    val id: Long,
    val type: String,
    val status: String,
    val createdAt: Instant,
)

data class FeedbackView(
    val id: Long,
    val type: String,
    val content: String,
    val status: String,
    val reply: String?,
    val handledAt: Instant?,
    val createdAt: Instant,
)

@RestController
@RequestMapping("/api/v1/feedback")
class FeedbackController(
    private val feedbackRepository: FeedbackRepository,
) {

    @GetMapping
    fun list(@AuthenticationPrincipal jwt: Jwt): ApiResponse<List<FeedbackView>> {
        val userId = Actors.requireUserId(jwt.subject)
        val feedbacks = feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId)
        return ApiResponse.ok(
            feedbacks.map {
                FeedbackView(
                    id = requireNotNull(it.id),
                    type = it.type,
                    content = it.content,
                    status = it.status,
                    reply = it.reply,
                    handledAt = it.handledAt,
                    createdAt = it.createdAt,
                )
            },
        )
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun create(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: FeedbackCreateRequest,
    ): ApiResponse<FeedbackCreated> {
        val feedback = feedbackRepository.save(
            Feedback(
                userId = Actors.requireUserId(jwt.subject),
                type = request.type.name,
                content = request.content.trim(),
            ),
        )
        return ApiResponse.ok(
            FeedbackCreated(
                id = requireNotNull(feedback.id),
                type = feedback.type,
                status = feedback.status,
                createdAt = feedback.createdAt,
            ),
        )
    }
}
