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
    private var clockInTaskList: List<ClockInTask> = emptyList(),
    private val selectable: Boolean = false,
    private val onItemClick: (ClockInTask) -> Unit = {}
) :
    RecyclerView.Adapter<ClockInTaskAdapter.ViewHolder>() {

    private val selectedPositions = HashSet<Int>()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mRbSelectClockInTask: RadioButton = view.findViewById(R.id.rb_selectClockInTask)
        val mIvClockInTaskName: TextView = view.findViewById(R.id.tv_clockInTaskName)
        val mIvClockInTaskAbstract: TextView = view.findViewById(R.id.tv_clockInTaskAbstract)
        val mIvClockInTaskState: TextView = view.findViewById(R.id.tv_clockInTaskState)
    }

    fun submit(list: List<ClockInTask>) {
        clockInTaskList = list
        selectedPositions.clear()
        notifyDataSetChanged()
    }

    fun selectedTasks(): List<ClockInTask> =
        selectedPositions.mapNotNull { clockInTaskList.getOrNull(it) }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_clock_in_task, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            val task = clockInTaskList.getOrNull(position) ?: return@setOnClickListener
            if (selectable) {
                toggleSelection(position, viewHolder.mRbSelectClockInTask)
            } else {
                onItemClick(task)
            }
        }
        viewHolder.mRbSelectClockInTask.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            toggleSelection(position, viewHolder.mRbSelectClockInTask)
        }
        return viewHolder
    }

    private fun toggleSelection(position: Int, radioButton: RadioButton) {
        if (selectedPositions.contains(position)) {
            selectedPositions.remove(position)
            radioButton.isChecked = false
        } else {
            selectedPositions.add(position)
            radioButton.isChecked = true
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val clockInTask = clockInTaskList[position]
        holder.mIvClockInTaskName.text = clockInTask.name
        holder.mIvClockInTaskAbstract.text = clockInTask.abstract
        holder.mIvClockInTaskState.text = clockInTask.state

        holder.mRbSelectClockInTask.visibility = if (selectable) View.VISIBLE else View.GONE
        holder.mRbSelectClockInTask.isChecked = selectedPositions.contains(position)

        when {
            clockInTask.state == activity.getString(R.string.clockInTask_state_notClockedIn) -> {
                holder.mIvClockInTaskState.visibility = View.VISIBLE
                holder.mIvClockInTaskState.setTextColor(Color.RED) // 设置“未打卡”字体为红色
            }
            clockInTask.state == activity.getString(R.string.clockInTask_state_clockedIn) -> {
                holder.mIvClockInTaskState.visibility = View.VISIBLE
                holder.mIvClockInTaskState.setTextColor(activity.getColor(R.color.colorPureBlue)) // 已打卡为蓝色
            }
            clockInTask.state == MyApplication.CLOCK_IN_STATE_NULL -> {
                // 可添加的推荐任务不展示打卡状态
                holder.mIvClockInTaskState.visibility = View.GONE
            }
            else -> holder.mIvClockInTaskState.visibility = View.GONE
        }
    }

    override fun getItemCount() = clockInTaskList.size
}
