package com.qjh.eyehelp.bean

/**
 * 文章类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class Article(
    val title: String,
    val abstract: String,
    val imageId: Int,
    val remoteId: Long = 0L   // 服务端文章 id
)
