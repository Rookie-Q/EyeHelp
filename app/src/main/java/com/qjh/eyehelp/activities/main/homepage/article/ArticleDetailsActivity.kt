package com.qjh.eyehelp.activities.main.homepage.article

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.article.ArticleDetailsScreen
import com.qjh.eyehelp.ui.screen.article.ArticleDetailsViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 查看护眼文章内容Activity：页面已迁移到 Compose（ArticleDetailsScreen），
 * 正文由 ArticleDetailsViewModel 按 id 拉取，本类只负责提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class ArticleDetailsActivity : BaseActivity() {

    private val viewModel: ArticleDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val articleId = intent.getLongExtra("articleId", 0L)
        val articleTitle = intent.getStringExtra("articleTitle")
            ?: getString(R.string.txt_eyeHelpArticle)
        if (articleId <= 0L) {
            finish()
            return
        }

        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                ArticleDetailsScreen(
                    title = articleTitle,
                    article = state.article,
                    meta = state.meta,
                    onBack = ::finish,
                )
            }
        }
        observeViewModel()
        viewModel.load(articleId)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@ArticleDetailsActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
