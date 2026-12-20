package com.qjh.eyehelp.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.data.remote.SessionStore
import com.qjh.eyehelp.utils.login.LoginUtils
import com.stephentuso.welcome.WelcomeHelper

/**
 * 启动APP的第一个Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class LauncherActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTvAppLogo: TextView
    private lateinit var mProbarLauncher: ProgressBar

    private lateinit var welcomeScreen: WelcomeHelper
    private lateinit var myApplication: MyApplication
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)

        mTvAppLogo = findViewById(R.id.tv_appLogo)
        mProbarLauncher = findViewById(R.id.proBar_launcher)

        // 头像等文件均由系统选择器与网络层处理，启动不再申请存储权限
        showWelcomeActivity()
    }

    /**
     * 首次安装，打开欢迎界面
     */
    private fun showWelcomeActivity() {
        myApplication = applicationContext as MyApplication
        val isFirstInstall = myApplication.getFirstInstallState(this)
        welcomeScreen = WelcomeHelper(this, MyWelcomeActivity::class.java)
        // 显示启动界面2S后
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFirstInstall) {
                setProgressBarState(false)
                welcomeScreen.forceShow() // 如果是首次安装本应用，则显示欢迎界面
            } else {
                startNextActivity() // 否则跳过欢迎界面，直接打开下一个界面（登录界面或主界面）
            }
        }, 2000)
    }

    /**
     * 欢迎界面反馈结果
     */
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == WelcomeHelper.DEFAULT_WELCOME_SCREEN_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                setProgressBarState(true)
                // 保存首次安装状态为“非首次安装”，供下一次打开应用时参考是否显示欢迎界面
                myApplication.setFirstInstallState(this)
                startNextActivity()
            }
        }
    }

    /**
     * 显示或隐藏界面中的进度条
     * @param state true -> 显示进度条
     */
    private fun setProgressBarState(state: Boolean) {
        if (state) {
            mTvAppLogo.visibility = View.GONE
            mProbarLauncher.visibility = View.VISIBLE
        } else {
            mTvAppLogo.visibility = View.VISIBLE
            mProbarLauncher.visibility = View.GONE
        }
    }

    /**
     * 非首次安装，按本地会话判断登录状态，打开相应界面
     */
    private fun startNextActivity() {
        val isLogin = SessionStore(this).hasSession()
        if (isLogin) {
            // 已登录，打开主页
            LoginUtils.startHomepageActivity(this)
        } else {
            // 未登录，打开验证码登录界面
            val intent = Intent(this, CaptchaLoginActivity::class.java)
            startActivity(intent)
        }
        finish() // 结束应用
    }
    // endregion
}