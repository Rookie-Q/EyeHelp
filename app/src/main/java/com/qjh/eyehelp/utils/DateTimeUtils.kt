package com.qjh.eyehelp.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 获取当前时间工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object DateTimeUtils {

    /**
     * 获取当前时间
     */
    fun getFormattedDateTime(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formatter.format(Date())
    }

    /**
     * 将time转换为"HH:mm"形式
     */
    fun getFormattedTime(time: Date): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(time)
    }

    /**
     * 比较time与当前时间的大小，time = hour * 3600 + minute
     * @param hour      当前小时值
     * @param minute    当前分钟值
     * @return [Int]    返回相差的秒数，正数则time大于当前时间，负数则小于当前时间；相等则返回0
     */
    fun compareTime(hour: Int, minute: Int): Int {
        val calendar = Calendar.getInstance()
        val currentTime = calendar.get(Calendar.HOUR_OF_DAY) * 3600 + calendar.get(Calendar.MINUTE)
        return (hour * 3600 + minute) - currentTime
    }

    /**
     * 比较date与当前日期的大小，精确到小时
     * @param date    日期，"yyyy-MM-dd"格式
     * @return [Long] 返回相差的小时值，正数则date大于当前日期，负数则小于当前日期；相等则返回0
     */
    fun compareDate(date: String): Long {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return (formatter.parse(date)!!.time - Date().time) / 1000 / 3600 // date与当前时间相差的小时
    }
}