package com.qjh.eyehelp.activities.main.personal

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qjh.eyehelp.BuildConfig
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.data.remote.SessionStore
import com.qjh.eyehelp.ui.screen.setting.SystemSettingScreen
import com.qjh.eyehelp.ui.screen.setting.SystemSettingViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils

/**
 * 系统设置Activity：页面已迁移到 Compose（SystemSettingScreen），
 * 退出登录的令牌撤销由 SystemSettingViewModel 处理，本类负责提示与跳转。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class SystemSettingActivity : BaseActivity() {

    private val viewModel: SystemSettingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                SystemSettingScreen(
                    version = BuildConfig.VERSION_NAME,
                    phone = SessionStore(this).userPhone().orEmpty(),
                    onBack = ::finish,
                    onCheckUpdate = {
                        ToastUtils.showShortCenter(
                            this,
                            getString(R.string.txt_versionUpToDate),
                        )
                    },
                    onLogout = viewModel::logout,
                )
                LaunchedEffect(state.loggedOut) {
                    if (state.loggedOut) {
                        // 退出登录：回到登录页并清空返回栈
                        val intent = Intent(this@SystemSettingActivity, CaptchaLoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }
    }
}
