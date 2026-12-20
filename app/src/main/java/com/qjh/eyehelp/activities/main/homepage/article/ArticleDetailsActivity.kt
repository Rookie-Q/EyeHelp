package com.qjh.eyehelp.activities.main.homepage.article

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.databinding.ActivityArticleDetailsBinding
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 查看护眼文章内容Activity（对接服务端 /content/articles/{id}）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ArticleDetailsActivity : BaseActivity() {

    // region Attributes
    private lateinit var binding: ActivityArticleDetailsBinding
    private val contentRepository = ContentRepository()
    private val dateFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArticleDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val articleId = intent.getLongExtra("articleId", 0L)
        binding.tbvArticleDetails.setTitle(
            intent.getStringExtra("articleTitle") ?: getString(R.string.txt_eyeHelpArticle)
        )
        if (articleId <= 0L) {
            finish()
            return
        }
        loadArticle(articleId)
    }

    private fun loadArticle(articleId: Long) {
        lifecycleScope.launch {
            try {
                val article = contentRepository.article(articleId)
                binding.tvArticleDetailsTitle.text = article.title
                binding.tvArticleDetailsMeta.text = listOfNotNull(
                    article.category?.takeIf { it.isNotBlank() },
                    article.publishedAt?.let { formatDate(it) },
                ).joinToString(" · ")
                binding.tvArticleDetailsSummary.text = article.summary
                binding.tvArticleDetailsContent.text = article.content
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@ArticleDetailsActivity,
                    e.message ?: getString(R.string.txt_eyeHelpArticle)
                )
            }
        }
    }

    private fun formatDate(raw: String): String =
        runCatching { dateFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)
    // endregion
}
