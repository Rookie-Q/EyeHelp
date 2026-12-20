package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.Question
import com.qjh.eyehelp.data.remote.HealthAnswerBody
import com.qjh.eyehelp.utils.ToastUtils

/**
 * Question类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class QuestionAdapter(
    private val activity: BaseActivity,
    private val questions: List<Question>
) :
    RecyclerView.Adapter<QuestionAdapter.ViewHolder>(), RadioGroup.OnCheckedChangeListener {

    private var hasInitState: Boolean = false // 保证只初始化一次选择结果
    private val stateList = ArrayList<Boolean>() // item的选择结果，是=true
    private val unCheckIndexes = ArrayList<Int>() // 未选择的item的position

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvQuestion: TextView = view.findViewById(R.id.tv_question)
        val mRadioGroup: RadioGroup = view.findViewById(R.id.radioGroup)
        val mRbItemYes: RadioButton = view.findViewById(R.id.rb_yes)
        val mRbItemNo: RadioButton = view.findViewById(R.id.rb_no)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        if (!hasInitState) {
            initState()
            hasInitState = true
        }

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_question, parent, false)
        val viewHolder = ViewHolder(view)

        viewHolder.mRadioGroup.setOnCheckedChangeListener(this)
        viewHolder.mRbItemYes.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            stateList[position] = true
            if (unCheckIndexes.contains(position)) {
                unCheckIndexes.remove(position) // 选择了结果，则将该item从未选择列表中去除
            }
        }
        viewHolder.mRbItemNo.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            stateList[position] = false
            if (unCheckIndexes.contains(position)) {
                unCheckIndexes.remove(position) // 选择了结果，则将该item从未选择列表中去除
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val question = questions[position]
        val text = "问题${position + 1}：${question.question}"
        holder.mTvQuestion.text = text
        if (unCheckIndexes.contains(position)) {
            // 在滑动加载控件时，如果该item未选择，清除item的选择项，防止前面选择的item数据被加载到新的item中
            holder.mRadioGroup.clearCheck()
        } else {
            // 之前该item选择了结果，恢复之前选择的结果
            if (stateList[position])
                holder.mRbItemYes.isChecked = true
            else
                holder.mRbItemNo.isChecked = true
        }
    }

    override fun getItemCount() = questions.size

    private fun initState() {
        stateList.clear()
        unCheckIndexes.clear()
        for (i in questions.indices) {
            stateList.add(false)
            unCheckIndexes.add(i)
        }
    }

    fun getScore(): Int {
        var score = 0
        if (unCheckIndexes.size != 0) {
            ToastUtils.showShortCenter(activity, "请填写问题${unCheckIndexes[0] + 1}")
            score = -1
        } else {
            for (result in stateList) {
                if (result) {
                    score += 5
                }
            }
        }
        return score
    }

    /**
     * 导出每题的选择结果，交给服务端计算得分与等级。
     */
    fun getAnswers(): List<HealthAnswerBody> =
        stateList.mapIndexed { index, yes -> HealthAnswerBody(index, yes) }

    fun retest() {
        initState()
    }

    override fun onCheckedChanged(p0: RadioGroup, checkId: Int) {}
}