package com.qjh.eyehelp.bean

/**
 * 打卡任务
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ClockInTask(
    val name: String,
    val abstract: String,
    val state: String,
    val remoteId: Long = 0L,      // 服务端任务 id
    val targetMinutes: Int = 10  // 目标时长（分钟）
)
