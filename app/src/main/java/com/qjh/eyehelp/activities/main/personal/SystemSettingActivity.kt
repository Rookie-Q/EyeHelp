package com.qjh.eyehelp.activities.main.personal

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.login.CaptchaLoginActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView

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
        var text = resources.getInteger(R.integer.app_database_version).toFloat().toString()
        mTvVersionUpdate = findViewById(R.id.tv_itemValue_versionUpdate)
        mTvVersionUpdate.text = text // 显示当前系统版本
        // 版本更新
        mLyVersionUpdate = findViewById(R.id.ly_versionUpdate)
        mLyVersionUpdate.setOnClickListener {
            ToastUtils.showShortCenter(this, getString(R.string.txt_versionUpToDate))
        }

        // mLyLogout
        val myApplication = this.applicationContext as MyApplication
        val loginUser = myApplication.getLoginUser()
        text = loginUser.phoneNumber
        mTvLogout = findViewById(R.id.tv_itemValue_logout)
        mTvLogout.text = text // 显示当前登录用户的手机号码
        mLyLogout = findViewById(R.id.ly_logout)
        // 退出登录
        mLyLogout.setOnClickListener {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_logout))
                setMessage(getString(R.string.msg_logout))
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                    // 退出登录，重新打开登录界面
                    myApplication.setLoginState(this@SystemSettingActivity, false) // 重置登录状态
                    val intent =
                        Intent(this@SystemSettingActivity, CaptchaLoginActivity::class.java)
                    startActivity(intent)
                    finish() // 结束当前已登录
                }
                setNegativeButton(getString(R.string.txt_cancel), null)
                show()
            }
        }
    }
}