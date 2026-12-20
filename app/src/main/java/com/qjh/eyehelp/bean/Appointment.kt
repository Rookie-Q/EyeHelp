package com.qjh.eyehelp.bean


class Appointment(
    val location: String,
    val hospital: String,
    val physician: String,
    val type: String,
    val contactNumber: String,
    val familyMember: String,
    val note: String,
    val time: String,
    val state: String,
    val submitTime: String,
    val remoteId: Long = 0L)   // 服务端预约 id，本地旧数据为 0