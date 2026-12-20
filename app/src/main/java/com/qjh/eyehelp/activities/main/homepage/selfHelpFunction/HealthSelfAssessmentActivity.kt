package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.QuestionAdapter
import com.qjh.eyehelp.bean.Question
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 健康自评
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class HealthSelfAssessmentActivity : BaseActivity() {

    private lateinit var mTbvHealthSelfAssessment: TitleBackView
    private lateinit var mCtvHealthSelfAssessment: CardTitleView
    private lateinit var mRvHealthSelfAssessment: RecyclerView
    private lateinit var mBtnSubmit: Button
    private val questions = ArrayList<Question>()
    private val healthAssessmentRepository = HealthAssessmentRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health_self_assessment)

        // mTbvHealthSelfAssessment
        mTbvHealthSelfAssessment = findViewById(R.id.tbv_healthSelfAssessment)
        mTbvHealthSelfAssessment.setTitle(getString(R.string.txt_healthSelfAssessment)) // 设置标题为“健康自评”

        // mCtvHealthSelfAssessment
        mCtvHealthSelfAssessment = findViewById(R.id.ctv_healthSelfAssessment)
        mCtvHealthSelfAssessment.setTitle(getString(R.string.txt_eyeHabitAssessment))

        // mRvHealthSelfAssessment
        initQuestions() // 初始化问题
        val layoutManager = LinearLayoutManager(this)
        mRvHealthSelfAssessment = findViewById(R.id.rv_healthSelfAssessment)
        mRvHealthSelfAssessment.layoutManager = layoutManager
        val adapter = QuestionAdapter(this, questions)
        mRvHealthSelfAssessment.adapter = adapter

        // region mBtnSubmit
        mBtnSubmit = findViewById(R.id.btn_healthSelfAssessment_submit)
        mBtnSubmit.setOnClickListener {
            val score = adapter.getScore()
            if (score != -1) {
                submitAssessment(adapter)
            }
        }
        // endregion
    }

    /**
     * 答案提交到服务端，由服务端计算得分与等级。
     */
    private fun submitAssessment(adapter: QuestionAdapter) {
        mBtnSubmit.isEnabled = false
        lifecycleScope.launch {
            try {
                val result = healthAssessmentRepository.submit(adapter.getAnswers())
                mBtnSubmit.isEnabled = true
                showResultDialog(adapter, result.score, result.level)
            } catch (e: ApiException) {
                mBtnSubmit.isEnabled = true
                ToastUtils.showShortCenter(
                    this@HealthSelfAssessmentActivity,
                    e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                )
            }
        }
    }

    private fun showResultDialog(adapter: QuestionAdapter, score: Int, level: String) {
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.txt_tips))
            setMessage(
                getString(R.string.msg_evaluationCompleted) +
                        score + getString(R.string.txt_points) +
                        getString(R.string.msg_assessmentLevel, level)
            )
            setCancelable(false)
            setPositiveButton(getString(R.string.txt_retest)) { _, _ ->
                // 重新测评
                for (i in 0 until questions.size) {
                    val holder =
                        mRvHealthSelfAssessment.findViewHolderForAdapterPosition(i) as QuestionAdapter.ViewHolder?
                    holder?.mRadioGroup?.clearCheck()
                }
                adapter.retest()
            }
            setNegativeButton(getString(R.string.txt_close)) { _, _ ->
                finish() // 退出当前页面
            }
            show()
        }
    }

    private fun initQuestions() {
        questions.add(Question("是否有趴着看书或者写字的习惯"))
        questions.add(Question("是否有歪头看书或者写字的习惯"))
        questions.add(Question("是否经常走路、坐车也看书"))
        questions.add(Question("是否经常在强烈日照下看书"))
        questions.add(Question("是否经常在昏暗的灯光下看书"))
        questions.add(Question("是否有躺着看书的习惯"))
        questions.add(Question("是否可见很少定时远眺"))
        questions.add(Question("是否看书写字经常一次性用眼时长在40分钟以上"))
        questions.add(Question("是否有揉眼睛、眯眼睛的习惯"))
        questions.add(Question("是否每天都有玩手机、电脑、iPad等电子产品"))
        questions.add(Question("是否每天累计玩电子产品时长超过30分钟"))
        questions.add(Question("是否有在黑暗中玩手机、看电视的习惯"))
        questions.add(Question("是否不爱吃蔬菜水果"))
        questions.add(Question("是否常吃油炸食品"))
        questions.add(Question("是否常吃腌制食品"))
        questions.add(Question("是否常吃甜食"))
        questions.add(Question("是否很少参加户外锻炼"))
        questions.add(Question("是否喜欢钢琴、刺绣、围棋、拼图或其他高强度近距离用眼的项目"))
        questions.add(Question("家里没有使用专业的学生护眼灯"))
        questions.add(Question("没有每天认真坚持做眼保健操"))
    }
}