package com.qjh.eyehelp.activities.login

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.login.CodeVerifyScreen
import com.qjh.eyehelp.ui.screen.login.LoginScreen
import com.qjh.eyehelp.ui.screen.login.LoginViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.login.LoginUtils

/**
 * 登录Activity：一个页面承载“手机号 → 验证码”两步，
 * 老用户验证通过直接进主页，新用户带着注册令牌去资料补全页。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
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
                val state by loginViewModel.state.collectAsStateWithLifecycle()

                // 验证码页按返回键退回手机号页，而不是走退出逻辑
                BackHandler(enabled = state.step == LoginViewModel.Step.CODE) {
                    loginViewModel.backToPhone()
                }

                // 已注册用户：验证通过即进主页
                LaunchedEffect(state.navigateHome) {
                    if (state.navigateHome) {
                        loginViewModel.consumeNavigateHome()
                        LoginUtils.startHomepageActivity(this@CaptchaLoginActivity)
                        finish()
                    }
                }

                // 新用户：带注册令牌进入资料补全，登录页关闭避免回退到已用过的验证码
                LaunchedEffect(state.registration) {
                    val prompt = state.registration ?: return@LaunchedEffect
                    loginViewModel.consumeRegistrationPrompt()
                    startActivity(
                        Intent(this@CaptchaLoginActivity, RegisterActivity::class.java).apply {
                            putExtra(RegisterActivity.EXTRA_PHONE, prompt.phone)
                            putExtra(RegisterActivity.EXTRA_REGISTRATION_TOKEN, prompt.registrationToken)
                        },
                    )
                    finish()
                }

                when (state.step) {
                    LoginViewModel.Step.PHONE -> LoginScreen(viewModel = loginViewModel)
                    LoginViewModel.Step.CODE -> CodeVerifyScreen(viewModel = loginViewModel)
                }
            }
        }
    }
}
