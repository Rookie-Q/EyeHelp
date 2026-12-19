package com.qjh.eyehelp.activities.main.visionRecords

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import kotlinx.android.synthetic.main.activity_eye_health_development_records.*

class EyeHealthDevelopmentRecordsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_eye_health_development_records)


        // 设置Title为“眼健康发育档案”
        titleView.setTitle(getString(R.string.txt_eyeHealthDevelopmentRecords))
    }
}
