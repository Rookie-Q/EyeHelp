package com.qjh.eyehelp.activities

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.qjh.eyehelp.ui.screen.welcome.WelcomeScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme

/**
 * 欢迎界面：首次安装时展示三页引导（Compose），点击跳过/开始使用即完成。
 * 由 LauncherActivity 以 startActivityForResult 打开，RESULT_OK 表示已看过引导。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MyWelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                WelcomeScreen(onComplete = ::complete)
            }
        }
    }

    private fun complete() {
        setResult(Activity.RESULT_OK)
        finish()
    }
}
