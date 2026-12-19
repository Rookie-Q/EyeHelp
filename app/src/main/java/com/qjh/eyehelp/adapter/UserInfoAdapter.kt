package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.personal.UserInfo
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.view.AlertDialogView

/**
 * UserInfoItem类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class UserInfoAdapter(
    private val activity: BaseActivity,
    private val itemNameList: List<String>,
    private val userInfoList: List<UserInfo>
) :
    RecyclerView.Adapter<UserInfoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvItemTitle: TextView = view.findViewById(R.id.tv_userInfo_itemTitle)
        val mTvItemValue: TextView = view.findViewById(R.id.tv_userInfo_itemValue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_info, parent, false)
        val viewHolder = ViewHolder(view)

        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            val itemName = itemNameList[position]
            val userInfoItem = userInfoList[position]

            val myApplication = activity.applicationContext as MyApplication
            myApplication.setUserInfoItemView(activity, itemName, viewHolder.mTvItemValue)
            AlertDialogView.showDialog(
                activity,
                activity.getString(R.string.txt_change) + userInfoItem.title,
                itemName,
                userInfoItem.title,
                userInfoItem.value
            )
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val userInfoItem = userInfoList[position]
        holder.mTvItemTitle.text = userInfoItem.title
        holder.mTvItemValue.text = userInfoItem.value
    }

    override fun getItemCount() = userInfoList.size
}