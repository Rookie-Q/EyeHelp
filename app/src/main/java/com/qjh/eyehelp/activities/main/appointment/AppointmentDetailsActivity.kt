package com.qjh.eyehelp.activities.main.appointment

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.android.synthetic.main.activity_appointment_details.*

class AppointmentDetailsActivity : BaseActivity() {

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointment_details)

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
        mTvState.text = when (intent.getStringExtra("state")) {
            "confirmed" -> "已确认"
            "cancelled" -> "已取消"
            else -> "受理中"
        }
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

        // mBtnDelete
        mBtnDelete = findViewById(R.id.btn_deleteAppointment)
        mBtnDelete.setOnClickListener {
            ToastUtils.showShortCenter(this, "建设中，敬请期待...")
        }

        // mBtnChange
        mBtnChange = findViewById(R.id.btn_changeAppointment)
        mBtnChange.setOnClickListener {
            ToastUtils.showShortCenter(this, "建设中，敬请期待...")
        }
    }
}