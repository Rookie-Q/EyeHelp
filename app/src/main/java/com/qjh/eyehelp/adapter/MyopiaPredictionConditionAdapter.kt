package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.MyopiaPredictionCondition
import com.qjh.eyehelp.utils.ToastUtils
import com.wx.wheelview.widget.WheelViewDialog

/**
 * MyopiaPredictionCondition类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MyopiaPredictionConditionAdapter(
    private val activity: BaseActivity,
    private val myopiaPredictionConditionList: List<MyopiaPredictionCondition>
) :
    RecyclerView.Adapter<MyopiaPredictionConditionAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvItemText: TextView = view.findViewById(R.id.tv_prediction_itemText)
        val mTvItemValue: TextView = view.findViewById(R.id.tv_prediction_itemValue)
    }

    private val unSelectedIndexList = ArrayList<Int>()

    init {
        for (i in myopiaPredictionConditionList.indices) {
            unSelectedIndexList.add(i) // 刚开始所有项都未被选择
        }
    }

    /**
     * 检查是否还有选项未选择
     * @return [Boolean] true = 所有选项已选择
     */
    fun isAllItemsSelected() =
        if (unSelectedIndexList.isNotEmpty()) {
            val text = "${activity.getString(R.string.txt_selectPlease)} " +
                    myopiaPredictionConditionList[unSelectedIndexList[0]].itemText
            ToastUtils.showShortBottom(activity, text)
            false
        } else {
            val myApplication = activity.applicationContext as MyApplication
            myApplication.setConditionValues(conditionValues)
            true
        }

    private lateinit var key: String
    private val conditionValues = HashMap<String, String>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_myopia_prediction_condition, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            val data = ArrayList<String>()
            val wheelViewDialog = WheelViewDialog(activity)
            wheelViewDialog.setLoop(false)
            wheelViewDialog.setButtonText(activity.getString(R.string.txt_ok))
            wheelViewDialog.setOnDialogItemClickListener { pos, _ ->
                if (unSelectedIndexList.contains(position))
                    unSelectedIndexList.remove(position)
                viewHolder.mTvItemValue.text = data[pos]
                conditionValues[key] = data[pos]
            }
            val title = myopiaPredictionConditionList[position].itemText
            when (position) {
                0 -> {
                    // 初始近视年龄
                    data.clear()
                    for (i in 6..16) {
                        data.add("${i}周岁")
                    }
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    key = MyApplication.INITIAL_MYOPIA_AGE
                }
                1 -> {
                    // 初始近视度数
                    data.clear()
                    data.add("50度以下")
                    data.add("50-95度")
                    data.add("100-145度")
                    data.add("150-195度")
                    data.add("200-245度")
                    data.add("250-295度")
                    data.add("300-345度")
                    data.add("350-395度")
                    data.add("400-445度")
                    data.add("450-495度")
                    data.add("500度以上")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    key = MyApplication.INITIAL_MYOPIA_DEGREE
                }
                2 -> {
                    // 近视干预手段
                    data.clear()
                    data.add("视功能训练")
                    data.add("角膜塑性镜训练")
                    data.add("眼轴防控训练")
                    data.add("综合防控训练")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    key = MyApplication.MYOPIC_INTERVENTION_MEASURE
                }
                3 -> {
                    // 用眼行为习惯
                    data.clear()
                    data.add("优(75分以上)")
                    data.add("良(50<=得分<=75)")
                    data.add("中(25<=得分<50)")
                    data.add("差(0<=得分<25)")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    key = MyApplication.EYE_BEHAVIOR_HABITS
                }
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val myopiaPredictionCondition = myopiaPredictionConditionList[position]
        holder.mTvItemText.text = myopiaPredictionCondition.itemText
        holder.mTvItemValue.text = myopiaPredictionCondition.itemValue
    }

    override fun getItemCount() = myopiaPredictionConditionList.size
}