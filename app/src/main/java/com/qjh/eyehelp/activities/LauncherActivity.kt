package com.qjh.eyehelp.activities

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.db.MySQLiteOpenHelper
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
    private var permissionDialog: AlertDialog? = null
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)

        mTvAppLogo = findViewById(R.id.tv_appLogo)
        mProbarLauncher = findViewById(R.id.proBar_launcher)

        // 创建数据库：EyeHelp.db
        val dbHelper = MySQLiteOpenHelper(
            this,
            getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        dbHelper.writableDatabase

        // startActivity(Intent(this, ImageUploadActivity::class.java))

        // ***申请权限：内存卡存储权限
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1
            )
        } else {
            showWelcomeActivity()
        }
    }

    // ***权限处理结果
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1 -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    showWelcomeActivity()
                } else {
                    permissionDialog = AlertDialog.Builder(this@LauncherActivity).apply {
                        setTitle(getString(R.string.title_permissionFailed))
                        setMessage(getString(R.string.msg_allowPermission))
                        setCancelable(false)
                        setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                            this@LauncherActivity.finishAllActivities() // 不允许权限，则退出应用
                        }
                    }
                        .create()
                    permissionDialog?.show()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        permissionDialog?.dismiss()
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
     * 非首次安装，验证登录状态，打开相应界面
     */
    private fun startNextActivity() {
        val isLogin = myApplication.getLoginState(this)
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