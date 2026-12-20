package com.qjh.eyehelp.server.vision

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.CursorPage
import com.qjh.eyehelp.server.common.CursorPosition
import com.qjh.eyehelp.server.common.buildCursorPage
import com.qjh.eyehelp.server.common.encodeCursor
import com.qjh.eyehelp.server.domain.vision.VisionRecord
import com.qjh.eyehelp.server.domain.vision.VisionRecordRepository
import com.qjh.eyehelp.server.domain.vision.VisionSource
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class VisionRecordCreateRequest(
    @field:NotNull val measuredAt: Instant? = null,
    @field:NotNull val visualAcuityLeft: Double? = null,
    @field:NotNull val visualAcuityRight: Double? = null,
    val correctedVisionLeft: Double? = null,
    val correctedVisionRight: Double? = null,
    val axialLengthLeft: Double? = null,
    val axialLengthRight: Double? = null,
    val intraocularPressureLeft: Double? = null,
    val intraocularPressureRight: Double? = null,
    @field:NotNull val source: VisionSource? = null,
    @field:Size(max = 500) val note: String? = null,
)

data class VisionRecordView(
    val id: Long,
    val measuredAt: Instant,
    val visualAcuityLeft: Double,
    val visualAcuityRight: Double,
    val correctedVisionLeft: Double?,
    val correctedVisionRight: Double?,
    val axialLengthLeft: Double?,
    val axialLengthRight: Double?,
    val intraocularPressureLeft: Double?,
    val intraocularPressureRight: Double?,
    val source: VisionSource,
    val note: String?,
)

@RestController
@RequestMapping("/api/v1/vision-records")
@Transactional(readOnly = true)
class VisionController(
    private val visionRecordRepository: VisionRecordRepository,
) {

    @GetMapping
    fun list(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) cursor: String?,
        @RequestParam(defaultValue = "20") limit: Int,
    ): ApiResponse<CursorPage<VisionRecordView>> {
        val userId = Actors.requireUserId(jwt.subject)
        val pageSize = limit.coerceIn(1, 100)
        val position = cursor?.takeIf { it.isNotBlank() }?.let { CursorPosition.parse(it) }
        val records = if (position == null) {
            visionRecordRepository.findFirstPage(userId, PageRequest.of(0, pageSize + 1))
        } else {
            visionRecordRepository.findPageAfter(
                userId = userId,
                cursorTime = position.time,
                cursorUpper = position.exclusiveUpper,
                cursorId = position.id,
                pageable = PageRequest.of(0, pageSize + 1),
            )
        }
        val page = buildCursorPage(records, pageSize) { encodeCursor(it.measuredAt, requireNotNull(it.id)) }
        return ApiResponse.ok(CursorPage(page.items.map { it.toView() }, page.nextCursor))
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun create(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: VisionRecordCreateRequest,
    ): ApiResponse<VisionRecordView> {
        val record = VisionRecord(
            userId = Actors.requireUserId(jwt.subject),
            measuredAt = requireNotNull(request.measuredAt),
            visualAcuityLeft = requireNotNull(request.visualAcuityLeft),
            visualAcuityRight = requireNotNull(request.visualAcuityRight),
            correctedVisionLeft = request.correctedVisionLeft,
            correctedVisionRight = request.correctedVisionRight,
            axialLengthLeft = request.axialLengthLeft,
            axialLengthRight = request.axialLengthRight,
            intraocularPressureLeft = request.intraocularPressureLeft,
            intraocularPressureRight = request.intraocularPressureRight,
            source = requireNotNull(request.source),
            note = request.note,
        )
        return ApiResponse.ok(visionRecordRepository.save(record).toView())
    }

    private fun VisionRecord.toView(): VisionRecordView =
        VisionRecordView(
            id = requireNotNull(id),
            measuredAt = measuredAt,
            visualAcuityLeft = visualAcuityLeft,
            visualAcuityRight = visualAcuityRight,
            correctedVisionLeft = correctedVisionLeft,
            correctedVisionRight = correctedVisionRight,
            axialLengthLeft = axialLengthLeft,
            axialLengthRight = axialLengthRight,
            intraocularPressureLeft = intraocularPressureLeft,
            intraocularPressureRight = intraocularPressureRight,
            source = source,
            note = note,
        )
}
