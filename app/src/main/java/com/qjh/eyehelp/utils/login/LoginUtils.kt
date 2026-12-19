package com.qjh.eyehelp.utils.login

import android.content.Intent
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.BaseHomeActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.utils.ToastUtils

/**
 * 登录工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object LoginUtils {

    // region Attributes
    private var lastPressTime: Long = 0L        // 上次按下Back键的时间
    private const val timeExpired: Int = 2000   // 两次按下Back键的最长有效时间间隔为2S
    // endregion

    // region Functions
    /**
     * 按两次Back键才结束Activity，在activity的onBackPressed中调用但不要调用父类的onBackPressed方法
     */
    fun onBackPressed(activity: BaseActivity) {
        if (System.currentTimeMillis() - lastPressTime > timeExpired) {
            // 两次间隔在expiredTime外，则弹出Toast提示用户“再按一次退出程序”
            ToastUtils.showShortBottom(activity, activity.getString(R.string.btnTips_back))
            lastPressTime = System.currentTimeMillis()
        } else {
            activity.finishAllActivities() // 两次间隔在ExpiredTime内，直接退出程序
        }
    }

    /**
     * 打开主页，调用前请保证已有用户登录，即myApplication.mLoginUser!=null
     */
    fun startHomepageActivity(activity: BaseActivity) {
        val myApplication = activity.applicationContext as MyApplication
        if (myApplication.getLoginUser().phoneNumber.isNotEmpty()) {
            val intent = Intent(activity, BaseHomeActivity::class.java)
            activity.startActivity(intent)
        } else throw Exception(activity.getString(R.string.errorMsg_openHomepageError))
    }
    // endregion
}