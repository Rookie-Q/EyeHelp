package com.qjh.eyehelp.data.remote

/**
 * 消息接口：键集分页列表与标记已读。
 */
class MessageRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun listAll(limitPerPage: Int = 50, maxRecords: Int = 200): List<MessageDto> {
        val messages = mutableListOf<MessageDto>()
        var cursor: String? = null
        do {
            val page = apiCall { api.messages(cursor, limitPerPage) }
            messages += page.items
            cursor = page.nextCursor
        } while (cursor != null && messages.size < maxRecords)
        return messages
    }

    suspend fun markRead(messageId: Long): MessageDto =
        apiCall { api.markMessageRead(messageId) }
}
