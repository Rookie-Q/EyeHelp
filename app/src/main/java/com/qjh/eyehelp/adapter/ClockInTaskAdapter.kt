package com.qjh.eyehelp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.AddClockInTaskActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.ClockInActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.ClockInTask

/**
 * ClockInTask类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ClockInTaskAdapter(
    private val activity: BaseActivity,
    private val taskIdList: ArrayList<Int>?,
    private val clockInTaskList: ArrayList<ClockInTask>
) :
    RecyclerView.Adapter<ClockInTaskAdapter.ViewHolder>() {

    private val isTaskSelectedList = ArrayList<Boolean>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mRbSelectClockInTask: RadioButton = view.findViewById(R.id.rb_selectClockInTask)
        val mIvClockInTaskName: TextView = view.findViewById(R.id.tv_clockInTaskName)
        val mIvClockInTaskAbstract: TextView = view.findViewById(R.id.tv_clockInTaskAbstract)
        val mIvClockInTaskState: TextView = view.findViewById(R.id.tv_clockInTaskState)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_clock_in_task, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            if (position == 0) {
                if (activity  is ClockInActivity) {
                    activity.startClockInTaskDetailsActivity()
                }
                else if (activity is AddClockInTaskActivity) {
                    activity.startClockInTaskDetailsActivity()
                }
            }
        }
        viewHolder.mRbSelectClockInTask.setOnClickListener {
            isTaskSelectedList[viewHolder.adapterPosition] = viewHolder.mRbSelectClockInTask.isChecked
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val clockInTask = clockInTaskList[position]
        holder.mIvClockInTaskName.text = clockInTask.name
        holder.mIvClockInTaskAbstract.text = clockInTask.abstract
        holder.mIvClockInTaskState.text = clockInTask.state
        when {
            clockInTask.state == activity.getString(R.string.clockInTask_state_notClockedIn) ->
                holder.mIvClockInTaskState.setTextColor(Color.RED) // 设置“未打卡”字体为红色
            clockInTask.state == activity.getString(R.string.clockInTask_state_clockedIn) ->
                holder.mIvClockInTaskState.setTextColor(activity.getColor(R.color.colorPureBlue)) // 设置“已打卡”字体为蓝色
            clockInTask.state == MyApplication.CLOCK_IN_STATE_NULL -> {
                // 此为可添加的推荐打卡任务
                holder.mRbSelectClockInTask.visibility = View.VISIBLE // 可选择
                holder.mIvClockInTaskState.visibility = View.GONE
                isTaskSelectedList.add(false)
            }
        }
    }

    override fun getItemCount() = clockInTaskList.size

    /* 添加打卡任务 */
    fun addDataEnd(data: ClockInTask) {
        val position = clockInTaskList.size
        clockInTaskList.add(position, data)
        notifyItemInserted(position) // 添加动画
    }

    /* 删除打卡任务 */
    fun removeData(position: Int) {
        clockInTaskList.removeAt(position)
        notifyItemRemoved(position) // 删除动画
        notifyDataSetChanged()
    }

    /* 返回要添加的任务索引 */
    fun getSelectedTaskIndex(): ArrayList<Int> {
        val indexList = ArrayList<Int>()
        for (i in isTaskSelectedList.indices) {
            if (isTaskSelectedList[i]) {
                indexList.add(taskIdList!![i])
            }
        }
        return indexList
    }
}