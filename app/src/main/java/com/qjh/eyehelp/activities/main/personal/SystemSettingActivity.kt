package com.qjh.eyehelp.activities.main.personal

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.BuildConfig
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.data.remote.SessionStore
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 系统设置Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class SystemSettingActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mLyVersionUpdate: RelativeLayout
    private lateinit var mTvVersionUpdate: TextView
    private lateinit var mLyLogout: RelativeLayout
    private lateinit var mTvLogout: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_system_setting)

        // mTbv
        mTbv = findViewById(R.id.tbv_systemSetting)
        mTbv.setTitle(getString(R.string.txt_systemSetting)) // 设置标题为“系统设置”

        // mLyVersionUpdate
        mTvVersionUpdate = findViewById(R.id.tv_itemValue_versionUpdate)
        mTvVersionUpdate.text = BuildConfig.VERSION_NAME // 显示当前应用版本
        // 版本更新
        mLyVersionUpdate = findViewById(R.id.ly_versionUpdate)
        mLyVersionUpdate.setOnClickListener {
            ToastUtils.showShortCenter(this, getString(R.string.txt_versionUpToDate))
        }

        // mLyLogout
        mTvLogout = findViewById(R.id.tv_itemValue_logout)
        mTvLogout.text = SessionStore(this).userPhone().orEmpty() // 显示当前登录用户的手机号码
        mLyLogout = findViewById(R.id.ly_logout)
        // 退出登录
        mLyLogout.setOnClickListener {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_logout))
                setMessage(getString(R.string.msg_logout))
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                    // 退出登录：撤销服务端刷新令牌并清理本地会话
                    lifecycleScope.launch {
                        runCatching { AuthRepository().logout() }
                        val intent = Intent(
                            this@SystemSettingActivity,
                            CaptchaLoginActivity::class.java
                        )
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish() // 结束当前已登录页面
                    }
                }
                setNegativeButton(getString(R.string.txt_cancel), null)
                show()
            }
        }
    }
}