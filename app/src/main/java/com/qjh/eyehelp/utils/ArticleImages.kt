package com.qjh.eyehelp.utils

import com.qjh.eyehelp.R

/**
 * 服务端文章没有封面图时，按顺序循环使用本地配图。
 */
object ArticleImages {
    private val images = intArrayOf(
        R.drawable.bg_article_1,
        R.drawable.bg_article_2,
        R.drawable.bg_article_3,
        R.drawable.bg_article_4,
        R.drawable.bg_article_5,
        R.drawable.bg_article_6,
        R.drawable.bg_article_7,
        R.drawable.bg_article_8,
        R.drawable.bg_article_9,
        R.drawable.bg_article_10,
    )

    fun imageFor(index: Int): Int = images[index % images.size]
}
