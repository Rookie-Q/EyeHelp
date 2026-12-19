package com.qjh.eyehelp.activities.main.personal

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.core.content.ContextCompat
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.Feedback
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView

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
    private var feedbackType = "suggestion"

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

            feedbackType = "suggestion"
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

            feedbackType = "complaint"
        }
        // endregion

        // mBtnSubmit
        mEdtTxtSuggestions = findViewById(R.id.edtTxt_suggestions)
        mBtnSubmit = findViewById(R.id.btn_feedback_submit)
        mBtnSubmit.setOnClickListener {
            val feedbackContent = mEdtTxtSuggestions.text.toString().trim()
            if (feedbackContent.isEmpty()) {
                ToastUtils.showShortCenter(this, getString(R.string.txt_inputYourFeedback))
            } else {
                val myApplication = application as MyApplication
                val userId = myApplication.getLoginUser().id

                val feedback = Feedback(
                    userId,
                    feedbackType,
                    feedbackContent,
                    DateTimeUtils.getFormattedDateTime()
                )

                val dbHelper = MySQLiteOpenHelper(
                    this,
                    getString(R.string.app_database_name),
                    resources.getInteger(R.integer.app_database_version)
                )
                val db = dbHelper.writableDatabase
                if (dbHelper.insertFeedback(db, feedback)) {
                    AlertDialog.Builder(this).apply {
                        setTitle(getString(R.string.txt_feedbackSubmit_result))
                        setMessage(getString(R.string.txt_feedbackSubmit_successfully))
                        setCancelable(false)
                        setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                            finish()
                        }
                        show()
                    }
                } else {
                    ToastUtils.showShortCenter(this, getString(R.string.txt_feedbackSubmit_failed))
                }
            }
        }
    }
}