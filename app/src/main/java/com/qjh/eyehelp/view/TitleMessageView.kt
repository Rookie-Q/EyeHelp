package com.qjh.eyehelp.view

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Button
import android.widget.RelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.main.messageCenter.MessageCenterActivity

/**
 * 带‘消息中心’按钮的标题栏
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class TitleMessageView(context: Context, attrs: AttributeSet) : RelativeLayout(context, attrs) {

    private val mTvTitle: TextView
    private val mBtnMsg: Button // ‘消息中心’按钮

    init {
        LayoutInflater.from(context).inflate(R.layout.view_title_message, this)
        mTvTitle = findViewById(R.id.tv_titleMessageView_title)
        mBtnMsg = findViewById(R.id.btn_titleMessageView_message)
        mBtnMsg.setOnClickListener {
            val intent = Intent(context, MessageCenterActivity::class.java)
            context.startActivity(intent) // 打开‘消息中心’
        }
    }

    fun setTitle(title: String) {
        mTvTitle.text = title
    }
}