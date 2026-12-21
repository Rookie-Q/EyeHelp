package com.qjh.eyehelp.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.data.remote.SessionStore
import com.qjh.eyehelp.ui.screen.launcher.LauncherScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.login.LoginUtils

/**
 * 启动APP的第一个Activity：启动页已迁移到 Compose（LauncherScreen），
 * 这里只保留首次安装判断、引导页回调与登录态跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class LauncherActivity : BaseActivity() {

    private lateinit var myApplication: MyApplication

    /** 判断登录态期间显示加载圈 */
    private var loading by mutableStateOf(false)

    /** 引导页关闭后无论是否看完都继续进入应用，看完才记录为非首次安装。 */
    private val welcomeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            myApplication.setFirstInstallState(this)
        }
        loading = true
        startNextActivity()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                LauncherScreen(loading = loading)
            }
        }
        // 头像等文件均由系统选择器与网络层处理，启动不再申请存储权限
        showWelcomeActivity()
    }

    /**
     * 首次安装，打开欢迎界面
     */
    private fun showWelcomeActivity() {
        myApplication = applicationContext as MyApplication
        val isFirstInstall = myApplication.getFirstInstallState(this)
        // 显示启动界面2S后
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFirstInstall) {
                loading = false
                // 如果是首次安装本应用，则显示欢迎界面
                welcomeLauncher.launch(Intent(this, MyWelcomeActivity::class.java))
            } else {
                startNextActivity() // 否则跳过欢迎界面，直接打开下一个界面（登录界面或主界面）
            }
        }, 2000)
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
            startActivity(Intent(this, CaptchaLoginActivity::class.java))
        }
        finish() // 结束应用
    }
}
