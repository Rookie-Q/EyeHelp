package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.personal.UserInfo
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
    private val userInfoList: List<UserInfo>,
    private val editableItemNames: Set<String>,
    private val onEdit: (itemName: String, newValue: String) -> Unit
) :
    RecyclerView.Adapter<UserInfoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvItemTitle: TextView = view.findViewById(R.id.tv_userInfo_itemTitle)
        val mTvItemValue: TextView = view.findViewById(R.id.tv_userInfo_itemValue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_info, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val userInfoItem = userInfoList[position]
        holder.mTvItemTitle.text = userInfoItem.title
        holder.mTvItemValue.text = userInfoItem.value

        // 手机号等不可改字段仅展示
        val itemName = itemNameList[position]
        holder.itemView.setOnClickListener(
            if (itemName in editableItemNames) {
                {
                    AlertDialogView.showDialog(
                        activity,
                        activity.getString(R.string.txt_change) + userInfoItem.title,
                        itemName,
                        userInfoItem.title,
                        userInfoItem.value
                    ) { newValue -> onEdit(itemName, newValue) }
                }
            } else {
                null
            }
        )
    }

    override fun getItemCount() = userInfoList.size
}
