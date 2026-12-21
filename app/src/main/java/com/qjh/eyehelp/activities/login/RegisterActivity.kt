package com.qjh.eyehelp.activities.login

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.login.ProfileSetupScreen
import com.qjh.eyehelp.ui.screen.login.RegisterMessage
import com.qjh.eyehelp.ui.screen.login.RegisterViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import kotlinx.coroutines.launch

/**
 * 资料补全Activity：验证码通过但账号不存在时进入，只收集姓名、年龄与性别。
 * 注册成功即进入主页，本页销毁。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class RegisterActivity : BaseActivity() {

    companion object {
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_REGISTRATION_TOKEN = "extra_registration_token"
    }

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.setRegistrationToken(intent.getStringExtra(EXTRA_REGISTRATION_TOKEN))

        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()

                // 注册成功：提示后直接进主页
                LaunchedEffect(state.message) {
                    if (state.message != RegisterMessage.RegisterSuccess) {
                        return@LaunchedEffect
                    }
                    viewModel.onMessageShown()
                    ToastUtils.showShortCenter(
                        this@RegisterActivity,
                        getString(R.string.txt_registerSuccessfully_login),
                    )
                    LoginUtils.startHomepageActivity(this@RegisterActivity)
                    finish()
                }

                ProfileSetupScreen(
                    loading = state.loading,
                    onBack = ::finish,
                    onSubmit = { name, age, sex -> viewModel.register(name, age, sex) },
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
