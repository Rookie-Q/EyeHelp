package com.qjh.eyehelp.activities.main.visionRecords

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.databinding.ActivityRefractiveInterventionRecordsBinding

class RefractiveInterventionRecordsActivity : BaseActivity() {

    private lateinit var binding: ActivityRefractiveInterventionRecordsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRefractiveInterventionRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)



        // 设置Title为“眼屈光干预档案”
        binding.titleView.setTitle(getString(R.string.txt_refractiveInterventionRecords))
    }
}
