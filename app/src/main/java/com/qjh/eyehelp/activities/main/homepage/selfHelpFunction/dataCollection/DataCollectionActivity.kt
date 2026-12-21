package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.ui.screen.vision.DataCollectionScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme

/**
 * 线下数据采集入口Activity：页面已迁移到 Compose（DataCollectionScreen），
 * 这里只处理两个入口的跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class DataCollectionActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                DataCollectionScreen(
                    onBack = ::finish,
                    onWriteVisionData = {
                        // 填写视力数据
                        startActivity(Intent(this, WriteVisionDataActivity::class.java))
                    },
                    onOfflineDataCollection = {
                        // 线下数据采集：复用预约页面，带上采集类型
                        val intent = Intent(this, AppointmentActivity::class.java)
                        intent.putExtra(
                            MyApplication.APPOINTMENT_TYPE,
                            MyApplication.APPOINTMENT_DATA_COLLECTION,
                        )
                        startActivity(intent)
                    },
                )
            }
        }
    }
}
