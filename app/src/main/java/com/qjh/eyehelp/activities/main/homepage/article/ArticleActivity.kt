package com.qjh.eyehelp.activities.main.homepage.article

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.ArticleAdapter
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.view.TitleBackView

/**
 * 护眼咨询文章Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ArticleActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTbv: TitleBackView
    private lateinit var mRvArticle: RecyclerView
    private val articleList = ArrayList<Article>()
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

        initArticle() // 初始化文章数据
        val layoutManager = LinearLayoutManager(this)
        mRvArticle.layoutManager = layoutManager
        val adapter = ArticleAdapter(this, articleList)
        mRvArticle.adapter = adapter
    }

    private fun initArticle() {
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_1),
                getString(R.string.txt_articleAbstract_1),
                R.drawable.bg_article_1
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_2),
                getString(R.string.txt_articleAbstract_2),
                R.drawable.bg_article_2
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_3),
                getString(R.string.txt_articleAbstract_3),
                R.drawable.bg_article_3
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_4),
                getString(R.string.txt_articleAbstract_4),
                R.drawable.bg_article_4
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_5),
                getString(R.string.txt_articleAbstract_5),
                R.drawable.bg_article_5
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_6),
                getString(R.string.txt_articleAbstract_6),
                R.drawable.bg_article_6
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_7),
                getString(R.string.txt_articleAbstract_7),
                R.drawable.bg_article_7
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_8),
                getString(R.string.txt_articleAbstract_8),
                R.drawable.bg_article_8
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_9),
                getString(R.string.txt_articleAbstract_9),
                R.drawable.bg_article_9
            )
        )
        articleList.add(
            Article(
                getString(R.string.txt_articleTitle_10),
                getString(R.string.txt_articleAbstract_10),
                R.drawable.bg_article_10
            )
        )
    }
    // endregion
}