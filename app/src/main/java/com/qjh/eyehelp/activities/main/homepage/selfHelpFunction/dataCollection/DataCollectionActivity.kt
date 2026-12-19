package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.content.Intent
import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.application.MyApplication
import kotlinx.android.synthetic.main.activity_data_collection.*

class DataCollectionActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_collection)

        // region titleView
        // 设置Title为“数据采集”
        titleView.setTitle(getString(R.string.title_dataCollection))
        // endregion

        // region panel_writeVisionData
        panel_writeVisionData.setOnClickListener {
            val intent = Intent(this, WriteVisionDataActivity::class.java)
            startActivity(intent)
        }
        // endregion

        // region panel_offlineDataCollection
        panel_offlineDataCollection.setOnClickListener {
            val intent = Intent(this, AppointmentActivity::class.java)
            intent.putExtra(MyApplication.APPOINTMENT_TYPE, MyApplication.APPOINTMENT_DATA_COLLECTION)
            startActivity(intent)
        }
        // endregion
    }
}
