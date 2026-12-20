package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.content.Intent
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.databinding.ActivityDataCollectionBinding

class DataCollectionActivity : BaseActivity() {

    private lateinit var binding: ActivityDataCollectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDataCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // region titleView
        // 设置Title为“数据采集”
        binding.titleView.setTitle(getString(R.string.title_dataCollection))
        // endregion

        // region panel_writeVisionData
        binding.panelWriteVisionData.setOnClickListener {
            val intent = Intent(this, WriteVisionDataActivity::class.java)
            startActivity(intent)
        }
        // endregion

        // region panel_offlineDataCollection
        binding.panelOfflineDataCollection.setOnClickListener {
            val intent = Intent(this, AppointmentActivity::class.java)
            intent.putExtra(MyApplication.APPOINTMENT_TYPE, MyApplication.APPOINTMENT_DATA_COLLECTION)
            startActivity(intent)
        }
        // endregion
    }
}
