package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.VisionRecordCreateBody
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.databinding.ActivityWriteVisionDataBinding
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * 填写视力数据（提交到服务端 /vision-records）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class WriteVisionDataActivity : BaseActivity() {

    private lateinit var binding: ActivityWriteVisionDataBinding
    private val visionRecordRepository = VisionRecordRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWriteVisionDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // region titleView
        // 设置Title为“填写视力数据”
        binding.titleView.setTitle(getString(R.string.txt_writeVisionData))
        // endregion

        // region btn_submit
        binding.btnSubmit.setOnClickListener {
            // 提交视力数据到服务端
            val leftAcuity = readDouble(R.id.edtTxt_visualAcuity_left)
            val rightAcuity = readDouble(R.id.edtTxt_visualAcuity_right)
            if (leftAcuity == null || rightAcuity == null) {
                ToastUtils.showShortCenter(this, getString(R.string.enterTips_visualAcuity_empty))
                return@setOnClickListener
            }

            val body = VisionRecordCreateBody(
                measuredAt = Instant.now().toString(),
                visualAcuityLeft = leftAcuity,
                visualAcuityRight = rightAcuity,
                correctedVisionLeft = readDouble(R.id.edtTxt_correctedVision_left),
                correctedVisionRight = readDouble(R.id.edtTxt_correctedVision_right),
                axialLengthLeft = readDouble(R.id.edtTxt_axialLength_left),
                axialLengthRight = readDouble(R.id.edtTxt_axialLength_right),
                intraocularPressureLeft = readDouble(R.id.edtTxt_intraocularPressure_left),
                intraocularPressureRight = readDouble(R.id.edtTxt_intraocularPressure_right),
                source = "MANUAL",
            )
            submit(body)
        }
        // endregion
    }

    private fun submit(body: VisionRecordCreateBody) {
        binding.btnSubmit.isEnabled = false
        lifecycleScope.launch {
            try {
                visionRecordRepository.create(body)
                binding.btnSubmit.isEnabled = true
                ToastUtils.showShortCenter(
                    this@WriteVisionDataActivity,
                    getString(R.string.txt_visionRecordSaved)
                )
                finish()
            } catch (e: ApiException) {
                binding.btnSubmit.isEnabled = true
                ToastUtils.showShortCenter(
                    this@WriteVisionDataActivity,
                    e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                )
            }
        }
    }

    private fun readDouble(viewId: Int): Double? =
        findViewById<EditText>(viewId).text.toString().trim().toDoubleOrNull()
}
