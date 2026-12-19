package com.qjh.eyehelp.bean

/**
 * 用户历史一年内视力信息
 */
class HistoricalVision(
    val id: Int,
    val userId: Int,
    val type: String,
    val position: String,
    val jan: Float,
    val feb: Float,
    val mar: Float,
    val apr: Float,
    val may: Float,
    val jun: Float,
    val jul: Float,
    val aug: Float,
    val sep: Float,
    val oct: Float,
    val nov: Float,
    val dec: Float,
    val createTime: String)