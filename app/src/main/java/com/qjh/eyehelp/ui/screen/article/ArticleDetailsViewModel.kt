package com.qjh.eyehelp.ui.screen.article

import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ArticleDetailDto
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 护眼文章详情：按 id 拉取正文，并把分类与发布时间拼成元信息。
 */
class ArticleDetailsViewModel(
    private val repository: ContentRepository = AppRepositories.content,
) : BaseViewModel() {

    data class UiState(
        val article: ArticleDetailDto? = null,
        val meta: String = "",
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val dateFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())

    fun load(articleId: Long) {
        if (articleId <= 0L) {
            return
        }
        launchRequest(showLoading = false) {
            val article = repository.article(articleId)
            _state.update {
                it.copy(
                    article = article,
                    meta = listOfNotNull(
                        article.category?.takeIf { category -> category.isNotBlank() },
                        article.publishedAt?.let(::formatDate),
                    ).joinToString(" · "),
                )
            }
        }
    }

    private fun formatDate(raw: String): String =
        runCatching { dateFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)
}
