package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.csdn.roundview.RoundRelativeLayout
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.VisionStandardDto
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 视力标准Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionStandardActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mBtnStandard1: RoundRelativeLayout
    private lateinit var mBtnStandard2: RoundRelativeLayout
    private lateinit var mLlStandards: LinearLayout
    private val contentRepository = ContentRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vision_standard)

        // mTbv
        mTbv = findViewById(R.id.tbv_visionStandard)
        mTbv.setTitle(getString(R.string.txt_visionStandard)) // 设置标题为“视力标准”

        // mBtnStandard1
        mBtnStandard1 = findViewById(R.id.btn_visionDevelopmentStandard)
        mBtnStandard1.setOnClickListener {
            val intent = Intent(this, VisionStandard1Activity::class.java)
            startActivity(intent) // 打开VisionStandard1Activity
        }

        // mBtnStandard2
        mBtnStandard2 = findViewById(R.id.btn_ocularAxisDevelopmentStandard)
        mBtnStandard2.setOnClickListener {
            val intent = Intent(this, VisionStandard2Activity::class.java)
            startActivity(intent) // 打开VisionStandard2Activity
        }

        mLlStandards = findViewById(R.id.ll_visionStandard_standards)
        loadStandards()
    }

    /**
     * 服务端维护的视力标准文本，作为上方发育标准表格的补充参考。
     */
    private fun loadStandards() {
        lifecycleScope.launch {
            try {
                val standards = contentRepository.visionStandards()
                mLlStandards.removeAllViews()
                standards.forEach { addStandardView(it) }
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@VisionStandardActivity,
                    e.message ?: getString(R.string.txt_standardsReference)
                )
            }
        }
    }

    private fun addStandardView(standard: VisionStandardDto) {
        val title = TextView(this).apply {
            text = if (standard.type.isBlank()) {
                standard.title
            } else {
                "${standard.type} · ${standard.title}"
            }
            setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryGreen))
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(14), 0, dp(2))
        }
        val content = TextView(this).apply {
            text = standard.content
            textSize = 15f
            setLineSpacing(0f, 1.25f)
        }
        mLlStandards.addView(title)
        mLlStandards.addView(content)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
