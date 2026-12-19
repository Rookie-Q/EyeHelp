package com.qjh.eyehelp.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import com.qjh.eyehelp.R

/**
 * 自定义tableView前的titleView
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class TableTitleView(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {

    private val mTvNumber: TextView // 编号
    private val mTvTitle: TextView // 标题

    init {
        LayoutInflater.from(context).inflate(R.layout.view_table_title, this)
        mTvNumber = findViewById(R.id.tv_tableTitle_number)
        mTvTitle = findViewById(R.id.tv_tableTitle_title)
    }

    fun setNumber(num: Int) {
        mTvNumber.text = num.toString()
    }

    fun setTitle(title: String) {
        mTvTitle.text = title
    }
}