package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.FeedbackDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 反馈记录适配器：展示类型、内容、处理状态与管理员回复。
 */
class FeedbackRecordAdapter(
    private val activity: BaseActivity,
    private val items: List<FeedbackDto>,
) : RecyclerView.Adapter<FeedbackRecordAdapter.ViewHolder>() {

    private val timeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvType: TextView = view.findViewById(R.id.tv_feedbackRecordType)
        val mTvStatus: TextView = view.findViewById(R.id.tv_feedbackRecordStatus)
        val mTvContent: TextView = view.findViewById(R.id.tv_feedbackRecordContent)
        val mTvCreatedAt: TextView = view.findViewById(R.id.tv_feedbackRecordCreatedAt)
        val mTvReply: TextView = view.findViewById(R.id.tv_feedbackRecordReply)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_feedback_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.mTvType.text = activity.getString(
            if (item.type == "COMPLAINT") R.string.txt_complaint else R.string.txt_suggestions
        )
        holder.mTvStatus.text = activity.getString(
            if (item.status == "REPLIED") R.string.txt_feedbackStatusReplied
            else R.string.txt_feedbackStatusOpen
        )
        holder.mTvContent.text = item.content
        holder.mTvCreatedAt.text = formatTime(item.createdAt)
        val reply = item.reply
        if (reply.isNullOrBlank()) {
            holder.mTvReply.visibility = View.GONE
        } else {
            holder.mTvReply.visibility = View.VISIBLE
            holder.mTvReply.text = activity.getString(R.string.txt_feedbackReplyPrefix, reply)
        }
    }

    override fun getItemCount() = items.size

    private fun formatTime(raw: String): String =
        runCatching { timeFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)
}
