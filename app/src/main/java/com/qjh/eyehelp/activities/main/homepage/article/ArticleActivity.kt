package com.qjh.eyehelp.activities.main.homepage.article

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.ui.screen.article.ArticleListViewModel
import com.qjh.eyehelp.ui.screen.article.ArticleScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 护眼资讯文章Activity：页面已迁移到 Compose（ArticleScreen），
 * 数据由 ArticleListViewModel 提供，本类只负责错误提示与详情跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class ArticleActivity : BaseActivity() {

    private val viewModel: ArticleListViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val articles by viewModel.articles.collectAsStateWithLifecycle()
                ArticleScreen(
                    articles = articles,
                    onBack = ::finish,
                    onArticleClick = ::openArticle,
                )
            }
        }
        observeViewModel()
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@ArticleActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }

    /** 打开文章详情：没有服务端 id 的本地文章不跳转 */
    private fun openArticle(article: Article) {
        if (article.remoteId <= 0L) {
            return
        }
        val intent = Intent(this, ArticleDetailsActivity::class.java).apply {
            putExtra("articleId", article.remoteId)
            putExtra("articleTitle", article.title)
        }
        startActivity(intent)
    }
}
