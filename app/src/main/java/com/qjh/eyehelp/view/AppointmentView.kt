package com.qjh.eyehelp.view

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.main.appointment.AppointmentDetailsActivity
import com.qjh.eyehelp.bean.Appointment

/**
 * 预约项
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class AppointmentView(context: Context) : RelativeLayout(context) {

    private val mTvHospital: TextView // 预约门店
    private val mTvPhysician: TextView // 预约医师
    private val mTvTime: TextView // 预约时间
    private val mBtnDetails: Button // 查看详情
    private lateinit var mAppointment: Appointment

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.view_appointment, this)
        mTvHospital = view.findViewById(R.id.tv_appointment_hospital)
        mTvPhysician = view.findViewById(R.id.tv_appointment_physician)
        mTvTime = view.findViewById(R.id.tv_appointment_time)
        mBtnDetails = view.findViewById(R.id.btn_appointment_details)
        mBtnDetails.setOnClickListener {
            val intent = Intent(context, AppointmentDetailsActivity::class.java)
            intent.putExtra("appointmentId", mAppointment.remoteId)
            intent.putExtra("location", mAppointment.location)
            intent.putExtra("physician", mAppointment.physician)
            intent.putExtra("hospital", mAppointment.hospital)
            intent.putExtra("type", mAppointment.type)
            intent.putExtra("contactNumber", mAppointment.contactNumber)
            intent.putExtra("familyMember", mAppointment.familyMember)
            intent.putExtra("note", mAppointment.note)
            val (date, time) = mAppointment.time.split(" ")
            intent.putExtra("date", date)
            intent.putExtra("time", time)
            intent.putExtra("state", mAppointment.state)
            intent.putExtra("submitTime", mAppointment.submitTime)
            context.startActivity(intent)
        }
    }

    fun setAppointment(appointment: Appointment) {
        mAppointment = appointment
        mTvHospital.text = mAppointment.hospital
        mTvPhysician.text = mAppointment.physician
        mTvTime.text = mAppointment.time
    }
}