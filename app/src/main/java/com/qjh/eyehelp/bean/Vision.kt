package com.qjh.eyehelp.bean

/**
 * 用户基本视力信息
 */
data class Vision(
    val id: Int,
    val userId: Int,
    val visualAcuityLeft: Float,
    val visualAcuityRight: Float,
    val correctedVisionLeft: Float,
    val correctedVisionRight: Float,
    val axialLengthLeft: Float,
    val axialLengthRight: Float,
    val intraocularPressureLeft: Float,
    val intraocularPressureRight: Float,
    val createTime: String)