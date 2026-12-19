package com.qjh.eyehelp.adapter

import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.Message
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.view.BadgeHelper

/**
 * Message类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MessageAdapter(
    private val activity: BaseActivity,
    private val messageList: List<Message>
) :
    RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mIvMessageImg: ImageView = view.findViewById(R.id.iv_messageImg)
        val mTvMessageTitle: TextView = view.findViewById(R.id.tv_messageTitle)
        val mTvMessageContent: TextView = view.findViewById(R.id.tv_messageContent)
        val mTvMessageSendTime: TextView = view.findViewById(R.id.tv_messageSendTime)
        val mViewBadgeMsg: View = view.findViewById(R.id.badge_msg)
        val mBadgeHelper = BadgeHelper(activity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_message, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            showMessage(position) // 显示消息内容

            val msg = messageList[position]
            if (msg.state == activity.getString(R.string.msgState_unread)) {
                msg.state = activity.getString(R.string.msgState_read)
                viewHolder.mBadgeHelper.setBadgeEnable(false)
                val dbHelper = MySQLiteOpenHelper(
                    activity,
                    activity.getString(R.string.app_database_name),
                    activity.resources.getInteger(R.integer.app_database_version)
                )
                val db = dbHelper.writableDatabase
                dbHelper.updateMessageState(db, msg.id, true) // 更新数据库中消息的已读状态
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val msg = messageList[position]
        try {
            val bitmap = BitmapFactory.decodeByteArray(msg.image, 0, msg.image.size)
            holder.mIvMessageImg.setImageBitmap(bitmap)
            holder.mTvMessageTitle.text = msg.title
            holder.mTvMessageContent.text = msg.content
            holder.mTvMessageSendTime.text = msg.sendTime
            if (msg.state == activity.getString(R.string.msgState_unread)) {
                // 设置未读红点
                holder.mBadgeHelper.apply {
                    setBadgeType(BadgeHelper.Type.TYPE_POINT)
                    setBadgeOverlap(false)
                    bindToTargetView(holder.mViewBadgeMsg)
                    setBadgeEnable(true)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getItemCount() = messageList.size

    /**
     * 查看消息的详细内容
     */
    private fun showMessage(position: Int) {
        AlertDialog.Builder(activity).apply {
            setTitle(messageList[position].title)
            setMessage(messageList[position].content)
            setCancelable(false)
            setPositiveButton(activity.getString(R.string.txt_ok), null)
            setNegativeButton(activity.getString(R.string.txt_cancel), null)
            show()
        }
    }
}