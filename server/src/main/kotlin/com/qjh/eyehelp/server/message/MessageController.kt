package com.qjh.eyehelp.server.message

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.CursorPage
import com.qjh.eyehelp.server.common.CursorPosition
import com.qjh.eyehelp.server.common.NotFoundException
import com.qjh.eyehelp.server.common.buildCursorPage
import com.qjh.eyehelp.server.common.encodeCursor
import com.qjh.eyehelp.server.domain.message.Message
import com.qjh.eyehelp.server.domain.message.MessageRepository
import org.springframework.data.domain.PageRequest
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class MessageView(
    val id: Long,
    val type: String,
    val title: String,
    val content: String,
    val read: Boolean,
    val createdAt: Instant,
)

@RestController
@RequestMapping("/api/v1/messages")
@Transactional(readOnly = true)
class MessageController(
    private val messageRepository: MessageRepository,
) {

    @GetMapping
    fun list(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) cursor: String?,
        @RequestParam(defaultValue = "20") limit: Int,
    ): ApiResponse<CursorPage<MessageView>> {
        val userId = Actors.requireUserId(jwt.subject)
        val pageSize = limit.coerceIn(1, 100)
        val position = cursor?.takeIf { it.isNotBlank() }?.let { CursorPosition.parse(it) }
        val messages = if (position == null) {
            messageRepository.findFirstPage(userId, PageRequest.of(0, pageSize + 1))
        } else {
            messageRepository.findPageAfter(
                userId = userId,
                cursorTime = position.time,
                cursorUpper = position.exclusiveUpper,
                cursorId = position.id,
                pageable = PageRequest.of(0, pageSize + 1),
            )
        }
        val page = buildCursorPage(messages, pageSize) { encodeCursor(it.createdAt, requireNotNull(it.id)) }
        return ApiResponse.ok(CursorPage(page.items.map { it.toView() }, page.nextCursor))
    }

    @PatchMapping("/{id}/read")
    @Transactional
    fun markRead(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: Long,
    ): ApiResponse<MessageView> {
        val userId = Actors.requireUserId(jwt.subject)
        val message = messageRepository.findById(id)
            .filter { it.userId == userId }
            .orElseThrow { NotFoundException("消息不存在") }

        if (!message.isRead) {
            message.isRead = true
            message.readAt = Instant.now()
            messageRepository.save(message)
        }
        return ApiResponse.ok(message.toView())
    }

    private fun Message.toView(): MessageView =
        MessageView(
            id = requireNotNull(id),
            type = type,
            title = title,
            content = content,
            read = isRead,
            createdAt = createdAt,
        )
}
