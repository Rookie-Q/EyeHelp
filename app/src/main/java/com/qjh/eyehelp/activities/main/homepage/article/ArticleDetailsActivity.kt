package com.qjh.eyehelp.activities.main.homepage.article

import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.view.TitleBackView

/**
 * 查看护眼文章内容Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ArticleDetailsActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTbvArticle1: TitleBackView
    private lateinit var mTbvArticle4: TitleBackView
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val articleId = intent.getIntExtra("articleId", 1)
        if (articleId == 1) {
            setContentView(R.layout.activity_article_1)
            mTbvArticle1 = findViewById(R.id.tbv_article_1)
            mTbvArticle1.setTitle(getString(R.string.txt_articleTitle_1))
        } else if (articleId == 4) {
            setContentView(R.layout.activity_article_4)
            mTbvArticle4 = findViewById(R.id.tbv_article_4)
            mTbvArticle4.setTitle(getString(R.string.txt_articleTitle_4))
        }
    }
    // endregion
}