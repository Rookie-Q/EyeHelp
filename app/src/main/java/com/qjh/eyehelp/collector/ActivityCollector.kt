package com.qjh.eyehelp.collector

import android.app.Activity

/**
 * 用于随时随地退出程序
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object ActivityCollector {
    private val activities = ArrayList<Activity>()

    fun addActivity(activity: Activity) {
        activities.add(activity)
    }

    fun removeActivity(activity: Activity) {
        activities.remove(activity)
    }

    fun finishAll() {
        for (activity in activities) {
            if (!activity.isFinishing) {
                activity.finish()
            }
        }
        activities.clear()
    }
}