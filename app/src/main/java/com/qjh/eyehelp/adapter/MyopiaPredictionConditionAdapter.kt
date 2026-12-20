package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.MyopiaPredictionCondition
import com.qjh.eyehelp.utils.ToastUtils
import com.wx.wheelview.widget.WheelViewDialog

/**
 * 用户选择的近视预测条件，用于提交服务端计算。
 */
data class MyopiaPredictionSelection(
    val initialAge: Int,
    val initialDegree: Int,
    val intervention: String,
    val habitLevel: String,
)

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

    // 条件位置 -> 选项下标
    private val selectedOptions = HashMap<Int, Int>()

    private val ageLabels = (6..16).map { "${it}周岁" }
    private val degreeLabels = listOf(
        "50度以下", "50-95度", "100-145度", "150-195度", "200-245度",
        "250-295度", "300-345度", "350-395度", "400-445度", "450-495度", "500度以上"
    )
    // 度数区间取中值，与 degreeLabels 一一对应
    private val degreeValues = listOf(25, 75, 125, 175, 225, 275, 325, 375, 425, 475, 550)
    private val interventionLabels = listOf(
        "视功能训练", "角膜塑性镜训练", "眼轴防控训练", "综合防控训练"
    )
    private val interventionValues = listOf(
        "VISION_TRAINING", "ORTHOKERATOLOGY", "AXIAL_CONTROL", "COMPREHENSIVE"
    )
    private val habitLabels = listOf(
        "优(75分以上)", "良(50<=得分<=75)", "中(25<=得分<50)", "差(0<=得分<25)"
    )
    private val habitValues = listOf("EXCELLENT", "GOOD", "FAIR", "POOR")

    /**
     * 收集全部条件的选择结果；存在未选择项时提示并返回 null。
     */
    fun selection(): MyopiaPredictionSelection? {
        val missing = myopiaPredictionConditionList.indices.firstOrNull { !selectedOptions.containsKey(it) }
        if (missing != null) {
            val text = "${activity.getString(R.string.txt_selectPlease)} " +
                    myopiaPredictionConditionList[missing].itemText
            ToastUtils.showShortBottom(activity, text)
            return null
        }
        return MyopiaPredictionSelection(
            initialAge = 6 + selectedOptions.getValue(0),
            initialDegree = degreeValues[selectedOptions.getValue(1)],
            intervention = interventionValues[selectedOptions.getValue(2)],
            habitLevel = habitValues[selectedOptions.getValue(3)],
        )
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_myopia_prediction_condition, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            if (position == RecyclerView.NO_POSITION) {
                return@setOnClickListener
            }
            val labels = labelsOf(position)
            val wheelViewDialog = WheelViewDialog(activity)
            wheelViewDialog.setLoop(false)
            wheelViewDialog.setButtonText(activity.getString(R.string.txt_ok))
            wheelViewDialog.setTitle(myopiaPredictionConditionList[position].itemText)
            wheelViewDialog.setItems(labels)
            wheelViewDialog.setOnDialogItemClickListener { pos, _ ->
                val selected = if (pos in labels.indices) pos else 0
                selectedOptions[position] = selected
                viewHolder.mTvItemValue.text = labels[selected]
            }
            wheelViewDialog.show()
        }
        return viewHolder
    }

    private fun labelsOf(position: Int): ArrayList<String> = when (position) {
        0 -> ArrayList(ageLabels)
        1 -> ArrayList(degreeLabels)
        2 -> ArrayList(interventionLabels)
        else -> ArrayList(habitLabels)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val myopiaPredictionCondition = myopiaPredictionConditionList[position]
        holder.mTvItemText.text = myopiaPredictionCondition.itemText
        holder.mTvItemValue.text = myopiaPredictionCondition.itemValue
    }

    override fun getItemCount() = myopiaPredictionConditionList.size
}
