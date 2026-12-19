package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.app.Activity
import android.os.Bundle
import android.widget.EditText
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import kotlinx.android.synthetic.main.activity_write_vision_data.*

/**
 * 填写视力数据
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class WriteVisionDataActivity : BaseActivity() {

    private val leftVisionDataList = ArrayList<String>()
    private val rightVisionDataList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write_vision_data)

        // region titleView
        // 设置Title为“填写视力数据”
        titleView.setTitle(getString(R.string.txt_writeVisionData))
        // endregion

        // region btn_submit
        btn_submit.setOnClickListener {
            // 修改视力数据
            val leftEditTextViewIdList = listOf(
                R.id.edtTxt_visualAcuity_left,
                R.id.edtTxt_correctedVision_left,
                R.id.edtTxt_axialLength_left,
                R.id.edtTxt_intraocularPressure_left
            )

            val rightEditTextViewIdList = listOf(
                R.id.edtTxt_visualAcuity_right,
                R.id.edtTxt_correctedVision_right,
                R.id.edtTxt_axialLength_right,
                R.id.edtTxt_intraocularPressure_right
            )

            for (i in leftEditTextViewIdList.indices) {
                val leftVisionData =
                    findViewById<EditText>(leftEditTextViewIdList[i]).text.toString().trim()
                val rightVisionData =
                    findViewById<EditText>(rightEditTextViewIdList[i]).text.toString().trim()

                leftVisionDataList.add(leftVisionData)
                rightVisionDataList.add(rightVisionData)
            }


            val intent = intent
            intent.putExtra("leftVisionDataList", leftVisionDataList)
            intent.putExtra("rightVisionDataList", rightVisionDataList)
            setResult(Activity.RESULT_OK, intent)

            finish()
        }
        // endregion
    }
}
