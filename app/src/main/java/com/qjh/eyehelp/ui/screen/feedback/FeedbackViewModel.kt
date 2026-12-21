package com.qjh.eyehelp.ui.screen.feedback

import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.FeedbackDto
import com.qjh.eyehelp.data.remote.FeedbackRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 意见反馈：类型切换、内容校验、提交与历史记录。
 * 服务端 DTO 在这里转换成界面模型，时间统一格式化，界面只负责渲染。
 */
class FeedbackViewModel(
    private val repository: FeedbackRepository = AppRepositories.feedback,
) : BaseViewModel() {

    data class FeedbackRecord(
        val id: Long,
        val type: String,
        val content: String,
        val status: String,
        val reply: String?,
        val createdAt: String,
    )

    data class UiState(
        val type: String = TYPE_SUGGESTION,
        val content: String = "",
        val feedbacks: List<FeedbackRecord> = emptyList(),
        val loaded: Boolean = false,
        val submitting: Boolean = false,
        val submitted: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setType(type: String) {
        if (type != TYPE_SUGGESTION && type != TYPE_COMPLAINT) {
            return
        }
        _state.update { it.copy(type = type) }
    }

    fun setContent(content: String) {
        _state.update { it.copy(content = content) }
    }

    fun refreshHistory() {
        launchRequest(showLoading = false) {
            val feedbacks = repository.list().map { it.toUiModel() }
            _state.update { it.copy(feedbacks = feedbacks, loaded = true) }
        }
    }

    fun submit() {
        if (_state.value.submitting) {
            return
        }
        val trimmed = _state.value.content.trim()
        if (trimmed.isEmpty()) {
            setErrorRes(R.string.txt_inputYourFeedback)
            return
        }
        if (trimmed.length < MIN_CONTENT_LENGTH) {
            setErrorRes(R.string.txt_feedbackTooShort)
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                repository.submit(_state.value.type, trimmed)
                _state.update { it.copy(submitted = true, content = "") }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }

    /** 成功弹窗展示后清除。 */
    fun consumeSubmitted() {
        _state.update { it.copy(submitted = false) }
    }

    private fun FeedbackDto.toUiModel(): FeedbackRecord = FeedbackRecord(
        id = id,
        type = type,
        content = content,
        status = status,
        reply = reply?.takeIf { it.isNotBlank() },
        createdAt = formatTime(createdAt),
    )

    /** 服务端时间是 ISO 字符串，统一格式化成“yyyy-MM-dd HH:mm” */
    private fun formatTime(raw: String): String =
        runCatching { TIME_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

    companion object {
        const val TYPE_SUGGESTION = "SUGGESTION"
        const val TYPE_COMPLAINT = "COMPLAINT"

        const val STATUS_OPEN = "OPEN"
        const val STATUS_REPLIED = "REPLIED"

        private const val MIN_CONTENT_LENGTH = 5

        private val TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    }
}
