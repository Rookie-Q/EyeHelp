package com.qjh.eyehelp.bean

/**
 * 处方表
 * @author  qjh
 * @date    2022-01-01
 */
data class Prescription (
    val id: Long,
    val name: String,
    val function: String,
    val component: String,
    val usage: String,
    val dosage: String,
    val fitPeople: String,
    val note: String,
    val createTime: String)