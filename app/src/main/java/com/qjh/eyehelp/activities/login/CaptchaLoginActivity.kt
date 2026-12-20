package com.qjh.eyehelp.activities.login

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.login.LoginScreen
import com.qjh.eyehelp.ui.screen.login.LoginViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.login.LoginUtils

/**
 * 验证码登录Activity（Compose 新版界面，状态与网络逻辑在 LoginViewModel）
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-20
 */
class CaptchaLoginActivity : BaseActivity() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            LoginUtils.onBackPressed(this@CaptchaLoginActivity) // 按两下Back键才退出
        }

        // 渐变头部延伸到状态栏下方，状态栏用浅色图标
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        setContent {
            EyeHelpTheme {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        LoginUtils.startHomepageActivity(this@CaptchaLoginActivity)
                        finish() // 成功跳转之后销毁当前页面
                    },
                    onRegisterClick = {
                        startActivity(Intent(this@CaptchaLoginActivity, RegisterActivity::class.java))
                    },
                    onRegisterWithToken = { phone, registrationToken ->
                        startActivity(
                            Intent(this@CaptchaLoginActivity, RegisterActivity::class.java).apply {
                                putExtra(RegisterActivity.EXTRA_PHONE, phone)
                                putExtra(RegisterActivity.EXTRA_REGISTRATION_TOKEN, registrationToken)
                            },
                        )
                    },
                )
            }
        }
    }
}
