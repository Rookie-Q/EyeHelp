package com.qjh.eyehelp.server.assessment

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.assessment.HealthAssessment
import com.qjh.eyehelp.server.domain.assessment.HealthAssessmentRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class HealthAnswer(
    @field:Min(0) val questionIndex: Int = 0,
    val yes: Boolean = false,
)

data class HealthAssessmentCreateRequest(
    @field:NotEmpty @field:Size(max = 50) val answers: List<HealthAnswer> = emptyList(),
)

data class HealthAssessmentView(
    val id: Long,
    val score: Int,
    val level: String,
    val createdAt: Instant,
)

data class HealthAssessmentStatus(
    val assessed: Boolean,
    val score: Int? = null,
    val level: String? = null,
    val createdAt: Instant? = null,
)

/**
 * 健康自评：服务端根据答案计算得分与等级，保留最近一次结果。
 */
@RestController
@RequestMapping("/api/v1/health-assessment")
@Transactional(readOnly = true)
@Validated
class HealthAssessmentController(
    private val healthAssessmentRepository: HealthAssessmentRepository,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun submit(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: HealthAssessmentCreateRequest,
    ): ApiResponse<HealthAssessmentView> {
        val score = request.answers.count { it.yes } * 5
        val assessment = healthAssessmentRepository.save(
            HealthAssessment(
                userId = Actors.requireUserId(jwt.subject),
                score = score,
                level = levelOf(score),
                answers = request.answers.filter { it.yes }
                    .joinToString(",") { it.questionIndex.toString() },
            ),
        )
        return ApiResponse.ok(
            HealthAssessmentView(
                id = requireNotNull(assessment.id),
                score = assessment.score,
                level = assessment.level,
                createdAt = assessment.createdAt,
            ),
        )
    }

    @GetMapping("/latest")
    fun latest(@AuthenticationPrincipal jwt: Jwt): ApiResponse<HealthAssessmentStatus> {
        val userId = Actors.requireUserId(jwt.subject)
        val assessment = healthAssessmentRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
            ?: return ApiResponse.ok(HealthAssessmentStatus(assessed = false))
        return ApiResponse.ok(
            HealthAssessmentStatus(
                assessed = true,
                score = assessment.score,
                level = assessment.level,
                createdAt = assessment.createdAt,
            ),
        )
    }

    private fun levelOf(score: Int): String = when {
        score >= 75 -> "优"
        score >= 50 -> "良"
        score >= 25 -> "中"
        else -> "差"
    }
}
