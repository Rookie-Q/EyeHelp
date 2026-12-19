package com.qjh.eyehelp.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Button
import android.widget.RelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity

/**
 * 带‘返回’按钮键的标题栏
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class TitleBackView(context: Context, attrs: AttributeSet) : RelativeLayout(context, attrs) {

    private val mBtnBack: Button // ‘返回’按钮
    private val mTvTitle: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.view_title_back, this)
        mBtnBack = findViewById(R.id.btn_titleBackView_back)
        mTvTitle = findViewById(R.id.tv_titleBackView_title)
        // 点击‘返回’按钮，结束当前Activity
        mBtnBack.setOnClickListener { (context as BaseActivity).finish() }
    }

    fun setTitle(title: String) {
        mTvTitle.text = title
    }
}