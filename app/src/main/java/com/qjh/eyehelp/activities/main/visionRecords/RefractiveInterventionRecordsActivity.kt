package com.qjh.eyehelp.activities.main.visionRecords

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import kotlinx.android.synthetic.main.activity_refractive_intervention_records.*

class RefractiveInterventionRecordsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_refractive_intervention_records)



        // 设置Title为“眼屈光干预档案”
        titleView.setTitle(getString(R.string.txt_refractiveInterventionRecords))
    }
}
