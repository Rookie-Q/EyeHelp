package com.qjh.eyehelp.activities.login

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.login.RegisterMessage
import com.qjh.eyehelp.ui.screen.login.RegisterScreen
import com.qjh.eyehelp.ui.screen.login.RegisterViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import kotlinx.coroutines.launch

/**
 * 注册Activity：页面已迁移到 Compose（RegisterScreen），
 * 状态与网络逻辑在 RegisterViewModel，本类只负责表单输入、一次性提示与错误提示。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class RegisterActivity : BaseActivity() {

    companion object {
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_REGISTRATION_TOKEN = "extra_registration_token"

        // 姓名与年龄的长度上限，与旧布局 activity_register.xml 的 maxLength 保持一致
        private const val NAME_MAX_LENGTH = 20
        private const val AGE_MAX_LENGTH = 3
    }

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.setRegistrationToken(intent.getStringExtra(EXTRA_REGISTRATION_TOKEN))
        // 登录页带过来的手机号，作为手机号输入框的初始值
        val initialPhone = intent.getStringExtra(EXTRA_PHONE).orEmpty()
        val phoneMaxLength = resources.getInteger(R.integer.phoneNumber_maxLength)
        val captchaMaxLength = resources.getInteger(R.integer.captcha_length)

        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()

                var phone by rememberSaveable { mutableStateOf(initialPhone) }
                var captcha by rememberSaveable { mutableStateOf("") }
                var name by rememberSaveable { mutableStateOf("") }
                var age by rememberSaveable { mutableStateOf("") }

                // 一次性提示：验证码已发送、开发环境回显验证码、注册成功
                LaunchedEffect(state.message) {
                    val message = state.message ?: return@LaunchedEffect
                    when (message) {
                        RegisterMessage.CodeSent -> ToastUtils.showShortCenter(
                            this@RegisterActivity,
                            getString(R.string.txt_sent),
                        )

                        is RegisterMessage.DebugCode -> {
                            captcha = message.code // 开发环境把验证码回填到输入框
                            ToastUtils.showShortCenter(
                                this@RegisterActivity,
                                getString(R.string.msg_debugCode, message.code),
                            )
                        }

                        RegisterMessage.RegisterSuccess -> {
                            ToastUtils.showShortCenter(
                                this@RegisterActivity,
                                getString(R.string.txt_registerSuccessfully_login),
                            )
                            LoginUtils.startHomepageActivity(this@RegisterActivity)
                            finish() // 成功跳转之后销毁当前页面
                        }
                    }
                    viewModel.onMessageShown()
                }

                RegisterScreen(
                    state = state,
                    phone = phone,
                    captcha = captcha,
                    name = name,
                    age = age,
                    onPhoneChange = { phone = it.take(phoneMaxLength) },
                    onCaptchaChange = { captcha = it.take(captchaMaxLength) },
                    onNameChange = { name = it.take(NAME_MAX_LENGTH) },
                    onAgeChange = { age = it.take(AGE_MAX_LENGTH) },
                    onSendCaptcha = { viewModel.sendCode(phone.trim()) },
                    onRegister = {
                        viewModel.register(
                            phone = phone.trim(),
                            code = captcha.trim(),
                            name = name,
                            ageText = age,
                        )
                    },
                    onGotoLogin = ::finish, // 去登录，直接结束当前Activity
                )
            }
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@RegisterActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@RegisterActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
