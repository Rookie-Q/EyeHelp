package com.qjh.eyehelp.activities.main.visionRecords

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.databinding.ActivityEyeHealthDevelopmentRecordsBinding

class EyeHealthDevelopmentRecordsActivity : BaseActivity() {

    private lateinit var binding: ActivityEyeHealthDevelopmentRecordsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEyeHealthDevelopmentRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        // 设置Title为“眼健康发育档案”
        binding.titleView.setTitle(getString(R.string.txt_eyeHealthDevelopmentRecords))
    }
}
