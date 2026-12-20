package com.qjh.eyehelp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.personal.EditUserInfoActivity
import com.qjh.eyehelp.activities.main.personal.FeedbackActivity
import com.qjh.eyehelp.activities.main.personal.SystemSettingActivity
import com.qjh.eyehelp.bean.personal.Personal

/**
 * Personal类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class PersonalAdapter(
    private val activity: BaseActivity,
    private val personalList: List<Personal>
) :
    RecyclerView.Adapter<PersonalAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mIvPersonalItemImg: ImageView = view.findViewById(R.id.iv_personalItemImg)
        val mTvPersonalItemTxt: TextView = view.findViewById(R.id.tv_personalItemTxt)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_personal, parent, false)
        val viewHolder = ViewHolder(view)

        viewHolder.itemView.setOnClickListener {
            when (viewHolder.bindingAdapterPosition) {
                0 -> { // 个人信息
                    val intent = Intent(activity, EditUserInfoActivity::class.java)
                    activity.startActivity(intent)
                }
                1 -> { // 意见反馈
                    val intent = Intent(activity, FeedbackActivity::class.java)
                    activity.startActivity(intent)
                }
                2 -> { // 系统设置
                    val intent = Intent(activity, SystemSettingActivity::class.java)
                    activity.startActivity(intent)

                }
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val personalItem = personalList[position]
        holder.mIvPersonalItemImg.setImageResource(personalItem.imageId)
        holder.mTvPersonalItemTxt.text = personalItem.itemTxt
    }

    override fun getItemCount() = personalList.size
}