package com.qjh.eyehelp.application

import android.app.Application
import android.content.Context
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiClient

/**
 * 自定义Application，用于存放全局数据
 * @author  qjh
 * @date    2022-01-01
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }

    companion object {

        /* isFirstInstall */
        private const val IS_FIRST_INSTALL = "isFirstInstall"

        /* DataCollection */
        const val APPOINTMENT_TYPE = "appointmentType"
        const val APPOINTMENT_DATA_COLLECTION = "dataCollection"

        /* 护眼打卡 */
        const val CLOCK_IN_STATE_NULL = "noState"

        /* 预约 */
        private const val HAS_NEW_APPOINTMENT = "hasNewAppointment"
    }

    /* 预约 */
    fun setNewAppointment(context: BaseActivity, hasNewAppointment: Boolean) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(HAS_NEW_APPOINTMENT, hasNewAppointment)
        editor.apply()
    }

    fun getNewAppointment(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getBoolean(HAS_NEW_APPOINTMENT, false)
    }

    // region isFirstInstall [update 2022-01-01]
    /**
     * 设置安装状态为“非首次安装”
     */
    fun setFirstInstallState(context: BaseActivity) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(IS_FIRST_INSTALL, false)
        editor.apply()
    }

    /**
     * 返回首次安装状态
     * @return [Boolean] true -> 首次安装
     */
    fun getFirstInstallState(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getBoolean(IS_FIRST_INSTALL, true)
    }
    // endregion
}