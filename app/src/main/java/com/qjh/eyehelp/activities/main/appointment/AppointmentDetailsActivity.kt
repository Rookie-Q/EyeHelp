package com.qjh.eyehelp.activities.main.appointment

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import com.qjh.eyehelp.databinding.ActivityAppointmentDetailsBinding
import kotlinx.coroutines.launch

class AppointmentDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityAppointmentDetailsBinding

    private lateinit var mTbv: TitleBackView
    private lateinit var mCtv: CardTitleView
    private lateinit var mBtnDelete: Button
    private lateinit var mBtnChange: Button
    // Appointment Info
    private lateinit var mTvSubmitTime: TextView
    private lateinit var mTvState: TextView
    private lateinit var mTvLocation: TextView
    private lateinit var mTvHospital: TextView
    private lateinit var mTvPhysician: TextView
    private lateinit var mTvType: TextView
    private lateinit var mTvContactNumber: TextView
    private lateinit var mTvFamilyMember: TextView
    private lateinit var mTvDate: TextView
    private lateinit var mTvTime: TextView
    private lateinit var mTvNote: TextView

    private val appointmentRepository = AppointmentRepository()
    private var remoteId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        remoteId = intent.getLongExtra("appointmentId", 0L)

        // mTbv
        mTbv = findViewById(R.id.tbv_appointmentDetails)
        mTbv.setTitle(getString(R.string.title_appointmentDetails)) // 设置标题为“预约详情”

        // mCtv
        mCtv = findViewById(R.id.ctv_appointmentDetails)
        mCtv.setTitle(getString(R.string.txt_appointmentInfo))

        // 显示预约内容
        mTvSubmitTime = findViewById(R.id.tv_appointmentDetails_submitTime)
        mTvSubmitTime.text = intent.getStringExtra("submitTime")
        mTvState = findViewById(R.id.tv_appointmentDetails_state)
        mTvState.text = stateText(intent.getStringExtra("state"))
        mTvLocation = findViewById(R.id.tv_appointmentDetails_location)
        mTvLocation.text = intent.getStringExtra("location")
        mTvHospital = findViewById(R.id.tv_appointmentDetails_hospital)
        mTvHospital.text = intent.getStringExtra("hospital")
        mTvPhysician = findViewById(R.id.tv_appointmentDetails_physician)
        mTvPhysician.text = intent.getStringExtra("physician")
        mTvType = findViewById(R.id.tv_appointmentDetails_type)
        mTvType.text = intent.getStringExtra("type")
        mTvContactNumber = findViewById(R.id.tv_appointmentDetails_contactNumber)
        mTvContactNumber.text = intent.getStringExtra("contactNumber")
        mTvFamilyMember = findViewById(R.id.tv_appointmentDetails_familyMember)
        mTvFamilyMember.text = intent.getStringExtra("familyMember")
        mTvDate = findViewById(R.id.tv_appointmentDetails_date)
        mTvDate.text = intent.getStringExtra("date")
        mTvTime = findViewById(R.id.tv_appointmentDetails_time)
        mTvTime.text = intent.getStringExtra("time")
        mTvNote = findViewById(R.id.tv_appointmentDetails_note)
        mTvNote.text = intent.getStringExtra("note")

        // mBtnDelete -> 取消预约
        mBtnDelete = findViewById(R.id.btn_deleteAppointment)
        mBtnDelete.setOnClickListener {
            confirmCancel()
        }

        // mBtnChange
        mBtnChange = findViewById(R.id.btn_changeAppointment)
        mBtnChange.setOnClickListener {
            ToastUtils.showShortCenter(this, "建设中，敬请期待...")
        }
    }

    private fun confirmCancel() {
        if (remoteId <= 0L) {
            ToastUtils.showShortCenter(this, "该预约来自本地缓存，暂不支持取消")
            return
        }
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.txt_cancelAppointment))
            setMessage(getString(R.string.msg_cancelAppointment))
            setCancelable(false)
            setPositiveButton(getString(R.string.txt_ok)) { _, _ -> cancelAppointment() }
            setNegativeButton(getString(R.string.txt_cancel), null)
            show()
        }
    }

    private fun cancelAppointment() {
        lifecycleScope.launch {
            try {
                val updated = appointmentRepository.cancel(remoteId)
                mTvState.text = stateText(updated.status)
                val myApplication = applicationContext as MyApplication
                myApplication.setNewAppointment(this@AppointmentDetailsActivity, true)
                ToastUtils.showShortCenter(
                    this@AppointmentDetailsActivity,
                    getString(R.string.txt_cancelSuccessfully)
                )
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@AppointmentDetailsActivity,
                    e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                )
            }
        }
    }

    /**
     * 同时兼容本地状态（processing/confirmed/cancelled）与服务端状态枚举。
     */
    private fun stateText(state: String?): String = when (state) {
        "confirmed", "CONFIRMED" -> "已确认"
        "cancelled", "CANCELLED" -> "已取消"
        "completed", "COMPLETED" -> "已完成"
        else -> "受理中"
    }
}
