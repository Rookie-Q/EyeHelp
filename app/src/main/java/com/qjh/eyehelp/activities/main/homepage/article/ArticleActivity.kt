package com.qjh.eyehelp.activities.main.homepage.article

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.ArticleAdapter
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.utils.ArticleImages
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 护眼咨询文章Activity（对接服务端 /content/articles）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ArticleActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTbv: TitleBackView
    private lateinit var mRvArticle: RecyclerView
    private lateinit var adapter: ArticleAdapter
    private val contentRepository = ContentRepository()
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_article)

        // mTbv
        mTbv = findViewById(R.id.tbv_article)
        mTbv.setTitle(getString(R.string.txt_eyeHelpArticle)) // 设置标题为“护眼资讯”

        // mRvArticle
        mRvArticle = findViewById(R.id.rv_articleActivity_article)
        // 添加自定义分割线
        val divider = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        divider.setDrawable(ContextCompat.getDrawable(this, R.drawable.rv_divider_primary)!!)
        mRvArticle.addItemDecoration(divider)
        mRvArticle.layoutManager = LinearLayoutManager(this)
        adapter = ArticleAdapter(this)
        mRvArticle.adapter = adapter

        loadArticles()
    }

    private fun loadArticles() {
        lifecycleScope.launch {
            try {
                val articles = contentRepository.articles().mapIndexed { index, dto ->
                    Article(
                        title = dto.title,
                        abstract = dto.summary,
                        imageId = ArticleImages.imageFor(index),
                        remoteId = dto.id,
                    )
                }
                adapter.submit(articles)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@ArticleActivity,
                    e.message ?: getString(R.string.txt_eyeHelpArticle)
                )
            }
        }
    }
    // endregion
}
