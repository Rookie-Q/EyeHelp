package com.qjh.eyehelp.activities.main.personal

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.FeedbackRecordAdapter
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.FeedbackRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 意见反馈Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class FeedbackActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mBtnSuggestions: Button
    private lateinit var mBtnComplaint: Button
    private lateinit var mEdtTxtSuggestions: EditText
    private lateinit var mBtnSubmit: Button
    private lateinit var mRvHistory: RecyclerView
    private lateinit var mTvEmpty: TextView
    private var feedbackType = "SUGGESTION"
    private val feedbackRepository = FeedbackRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)

        // mTbv
        mTbv = findViewById(R.id.tbv_feedback)
        mTbv.setTitle(getString(R.string.txt_feedback)) // 设置标题为“意见反馈”

        // region mBtnSuggestions, mBtnComplaint
        mBtnSuggestions = findViewById(R.id.btn_suggestions)
        mBtnComplaint = findViewById(R.id.btn_complaint)
        mBtnSuggestions.setOnClickListener {
            mBtnSuggestions.background = getDrawable(R.drawable.btn_background_green)
            mBtnSuggestions.setTextColor(
                ContextCompat.getColor(this, android.R.color.white)
            )

            mBtnComplaint.background = getDrawable(R.drawable.btn_background_white)
            mBtnComplaint.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimaryGreen)
            )

            feedbackType = "SUGGESTION"
        }

        mBtnComplaint.setOnClickListener {
            mBtnComplaint.background = getDrawable(R.drawable.btn_background_green)
            mBtnComplaint.setTextColor(
                ContextCompat.getColor(this, android.R.color.white)
            )

            mBtnSuggestions.background = getDrawable(R.drawable.btn_background_white)
            mBtnSuggestions.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimaryGreen)
            )

            feedbackType = "COMPLAINT"
        }
        // endregion

        // mRvHistory
        mTvEmpty = findViewById(R.id.tv_feedbackEmpty)
        mRvHistory = findViewById(R.id.rv_feedbackHistory)
        mRvHistory.layoutManager = LinearLayoutManager(this)
        mRvHistory.adapter = FeedbackRecordAdapter(this, emptyList())

        // mBtnSubmit
        mEdtTxtSuggestions = findViewById(R.id.edtTxt_suggestions)
        mBtnSubmit = findViewById(R.id.btn_feedback_submit)
        mBtnSubmit.setOnClickListener {
            val feedbackContent = mEdtTxtSuggestions.text.toString().trim()
            when {
                feedbackContent.isEmpty() ->
                    ToastUtils.showShortCenter(this, getString(R.string.txt_inputYourFeedback))
                feedbackContent.length < 5 ->
                    ToastUtils.showShortCenter(this, getString(R.string.txt_feedbackTooShort))
                else -> submitFeedback(feedbackContent)
            }
        }

        loadHistory()
    }

    /**
     * 反馈提交到服务端，成功后可在此页查看管理员回复。
     */
    private fun submitFeedback(content: String) {
        mBtnSubmit.isEnabled = false
        lifecycleScope.launch {
            try {
                feedbackRepository.submit(feedbackType, content)
                mBtnSubmit.isEnabled = true
                AlertDialog.Builder(this@FeedbackActivity).apply {
                    setTitle(getString(R.string.txt_feedbackSubmit_result))
                    setMessage(getString(R.string.txt_feedbackSubmit_successfully))
                    setCancelable(false)
                    setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                        finish()
                    }
                    show()
                }
            } catch (e: ApiException) {
                mBtnSubmit.isEnabled = true
                ToastUtils.showShortCenter(
                    this@FeedbackActivity,
                    e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                )
            }
        }
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            try {
                val feedbacks = feedbackRepository.list()
                mTvEmpty.visibility = if (feedbacks.isEmpty()) View.VISIBLE else View.GONE
                mRvHistory.adapter = FeedbackRecordAdapter(this@FeedbackActivity, feedbacks)
            } catch (_: ApiException) {
                mTvEmpty.visibility = View.VISIBLE
            }
        }
    }
}
