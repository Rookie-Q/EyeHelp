package com.qjh.eyehelp.ui.screen.message

import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.MessageDto
import com.qjh.eyehelp.data.remote.MessageRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 消息中心：分页拉取与已读同步，DTO 在 ViewModel 里转换成界面模型，
 * 界面只观察 [state] 渲染列表与详情弹窗。
 */
class MessageCenterViewModel(
    private val repository: MessageRepository = AppRepositories.message,
) : BaseViewModel() {

    data class MessageItem(
        val id: Long = 0,
        val title: String = "",
        val content: String = "",
        val read: Boolean = false,
        val time: String = "",
    )

    data class UiState(
        val messages: List<MessageItem> = emptyList(),
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest {
            try {
                val messages = repository.listAll().map { it.toUiModel() }
                _state.update { it.copy(messages = messages, loaded = true) }
            } catch (e: ApiException) {
                // 失败也要结束首屏加载，由界面决定展示空态
                _state.update { it.copy(loaded = true) }
                throw e
            }
        }
    }

    /** 已读失败不阻塞浏览，静默重试由下次进入页面时刷新。 */
    fun markRead(messageId: Long) {
        if (messageId <= 0L) {
            return
        }
        viewModelScope.launch {
            runCatching { repository.markRead(messageId) }.onSuccess {
                _state.update { state ->
                    state.copy(
                        messages = state.messages.map {
                            if (it.id == messageId) it.copy(read = true) else it
                        },
                    )
                }
            }
        }
    }

    private fun MessageDto.toUiModel(): MessageItem = MessageItem(
        id = id,
        title = title,
        content = content,
        read = read,
        time = formatTime(createdAt),
    )

    /** 服务端时间是 ISO 字符串，统一格式化成“yyyy-MM-dd HH:mm” */
    private fun formatTime(raw: String): String =
        runCatching { TIME_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

    private companion object {
        val TIME_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    }
}
