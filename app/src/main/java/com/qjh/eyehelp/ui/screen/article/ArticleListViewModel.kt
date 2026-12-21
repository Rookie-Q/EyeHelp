package com.qjh.eyehelp.ui.screen.article

import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import com.qjh.eyehelp.utils.ArticleImages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 护眼资讯列表：首页与资讯页共用；首页不观察错误流，失败时保持其他模块可用。
 */
class ArticleListViewModel(
    private val repository: ContentRepository = AppRepositories.content,
) : BaseViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    fun refresh() {
        launchRequest(showLoading = false) {
            _articles.value = repository.articles().mapIndexed { index, dto ->
                Article(
                    title = dto.title,
                    abstract = dto.summary,
                    imageId = ArticleImages.imageFor(index),
                    remoteId = dto.id,
                )
            }
        }
    }
}
