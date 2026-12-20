package com.qjh.eyehelp.activities.main.appointment

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.AppointmentInfoAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.AppointmentInfo
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppointmentCreateBody
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.collections.ArrayList


class AppointmentActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mTvNowTime: TextView
    private lateinit var mCtv: CardTitleView
    private lateinit var mRvAppointment: RecyclerView
    private lateinit var mEdtTxtRemark: EditText
    private lateinit var mBtnSubmit: Button
    private val appointmentInfoList = ArrayList<AppointmentInfo>()
    private val appointmentRepository = AppointmentRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointment)

        // mTbv
        mTbv = findViewById(R.id.tbv_appointment)
        var isDataCollection = false
        val appointmentType: String? = intent.getStringExtra(MyApplication.APPOINTMENT_TYPE)
        if (appointmentType == MyApplication.APPOINTMENT_DATA_COLLECTION) {
            mTbv.setTitle(getString(R.string.txt_offlineDataCollection)) // 设置标题为“线下数据采集”
            isDataCollection = true
        }
        else
            mTbv.setTitle(getString(R.string.title_consultationAppointment)) // 设置标题为“问诊预约”

        // mTvNowTime
        mTvNowTime = findViewById(R.id.tv_nowTime)
        mTvNowTime.text = DateTimeUtils.getFormattedDateTime()

        // mCtv
        mCtv = findViewById(R.id.ctv_appointment)
        mCtv.setTitle(getString(R.string.txt_appointmentInfo))

        // mRvAppointment
        mRvAppointment = findViewById(R.id.rv_appointment)
        // 添加Android自带的分割线
        mRvAppointment.addItemDecoration(
            DividerItemDecoration(
                this,
                DividerItemDecoration.VERTICAL
            )
        )
        initAppointmentInfo() // 初始化预约信息项
        val layoutManager = LinearLayoutManager(this)
        mRvAppointment.layoutManager = layoutManager
        val adapter = AppointmentInfoAdapter(this, appointmentInfoList, isDataCollection)
        mRvAppointment.adapter = adapter

        // mBtnSubmit
        mBtnSubmit = findViewById(R.id.btn_appointment_submit)
        mBtnSubmit.setOnClickListener {
            // 提交预约
            if (!adapter.isAllItemsSelected()) {
                return@setOnClickListener
            }
            mEdtTxtRemark = findViewById(R.id.edtTxt_remark)
            val note = mEdtTxtRemark.text.trim().toString()
            val appointmentValues = adapter.getAppointmentValues()
            val scheduledAt = toIsoInstant(appointmentValues["time"])
            if (scheduledAt == null) {
                ToastUtils.showShortCenter(this, getString(R.string.txt_feedbackSubmit_failed))
                return@setOnClickListener
            }

            val body = AppointmentCreateBody(
                location = appointmentValues["location"]!!,
                hospital = appointmentValues["hospital"]!!,
                physician = appointmentValues["physician"]!!,
                type = appointmentValues["type"]!!,
                contactNumber = appointmentValues["contactNumber"]!!,
                familyMember = appointmentValues["familyMember"]!!,
                scheduledAt = scheduledAt,
                note = note.ifEmpty { null },
            )
            submitAppointment(body)
        }
    }

    private fun submitAppointment(body: AppointmentCreateBody) {
        mBtnSubmit.isEnabled = false
        lifecycleScope.launch {
            try {
                appointmentRepository.create(body)
                mBtnSubmit.isEnabled = true
                val myApplication = applicationContext as MyApplication
                myApplication.setNewAppointment(this@AppointmentActivity, true) // 用于刷新AppointmentFragment
                AlertDialog.Builder(this@AppointmentActivity).apply {
                    setTitle(getString(R.string.txt_feedbackSubmit_result))
                    setMessage(getString(R.string.txt_submitSuccessfully))
                    setCancelable(false)
                    setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                        finish()
                    }
                    show()
                }
            } catch (e: ApiException) {
                mBtnSubmit.isEnabled = true
                ToastUtils.showShortCenter(
                    this@AppointmentActivity,
                    e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                )
            }
        }
    }

    /**
     * 将界面的 "yyyy-MM-dd HH:mm:ss" 本地时间转换为服务端需要的 ISO 时间。
     */
    private fun toIsoInstant(localTime: String?): String? {
        if (localTime.isNullOrEmpty()) {
            return null
        }
        return runCatching {
            LocalDateTime.parse(localTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toString()
        }.getOrNull()
    }

    private fun initAppointmentInfo() {
        val selectStr = getString(R.string.txt_select)
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_location), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_store_hospital), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_physician), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_type), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_contactNumber), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_familyMember), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_date), selectStr))
        appointmentInfoList.add(AppointmentInfo(getString(R.string.txt_time), selectStr))
    }
}