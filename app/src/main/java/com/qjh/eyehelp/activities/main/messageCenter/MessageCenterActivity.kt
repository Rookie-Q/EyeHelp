package com.qjh.eyehelp.activities.main.messageCenter

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.MessageAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.Message
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.view.TitleBackView

/**
 * 消息中心Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MessageCenterActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTitleBackView: TitleBackView
    private lateinit var mRyMessage: RecyclerView
    private lateinit var mTvNoMsg: TextView
    private var messageList: ArrayList<Message>? = null
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message_center)

        // mTitleBackView
        mTitleBackView = findViewById(R.id.tbv_messageCenter)
        mTitleBackView.setTitle(getString(R.string.title_messageCenter)) // 设置标题为“消息中心”

        // region mRyMessage, mTvNoMsg
        mRyMessage = findViewById(R.id.ry_messageCenter_msg)
        mTvNoMsg = findViewById(R.id.tv_noMessage)
        initMessage() // 初始化消息数据
        if (messageList != null) {
            // 添加分割线
            mRyMessage.addItemDecoration(
                DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
            )
            val layoutManager = LinearLayoutManager(this)
            mRyMessage.layoutManager = layoutManager
            val adapter = MessageAdapter(this, messageList!!)
            mRyMessage.adapter = adapter
        } else {
            // 没有消息
            mRyMessage.visibility = View.GONE // 隐藏消息列表
            mTvNoMsg.visibility = View.VISIBLE // 显示“暂无消息”提示
        }
        // endregion
    }

    private fun initMessage() {
        val dbHelper = MySQLiteOpenHelper(
            this,
            getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        val db = dbHelper.writableDatabase
        val myApplication = applicationContext as MyApplication
        messageList = dbHelper.getMessage(db, myApplication.getLoginUser().id)
    }
    // endregion
}