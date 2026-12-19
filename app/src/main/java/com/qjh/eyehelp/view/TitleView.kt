package com.qjh.eyehelp.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.RelativeLayout
import android.widget.TextView
import com.qjh.eyehelp.R

/**
 * 自定义系统标题栏
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class TitleView(context: Context, attrs: AttributeSet) : RelativeLayout(context, attrs) {

    private val mTvTitle: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.view_title, this)
        mTvTitle = findViewById(R.id.tv_titleView_title)
    }

    fun setTitle(title: String) {
        mTvTitle.text = title
    }
}