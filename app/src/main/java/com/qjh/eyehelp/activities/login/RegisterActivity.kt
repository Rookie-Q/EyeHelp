package com.qjh.eyehelp.activities.login

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.data.remote.SmsPurpose
import com.qjh.eyehelp.utils.CountDownTimerUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import com.qjh.eyehelp.utils.login.SyntaxCheckUtils
import com.qjh.eyehelp.view.TitleView
import kotlinx.coroutines.launch

/**
 * 注册Activity（对接服务端 /auth/register 接口）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class RegisterActivity : BaseActivity() {

    companion object {
        const val EXTRA_PHONE = "extra_phone"
        const val EXTRA_REGISTRATION_TOKEN = "extra_registration_token"
    }

    // region Attributes
    private lateinit var mTitleView: TitleView
    private lateinit var mBtnGotoLogin: Button

    private lateinit var mEdtPhoneNumber: EditText
    private lateinit var mIvPhoneNumber: ImageView
    private lateinit var mBtnClearPhoneNumber: Button

    private lateinit var mEdtCaptcha: EditText
    private lateinit var mIvCaptcha: ImageView
    private lateinit var mBtnClearCaptcha: Button
    private lateinit var mBtnSendCaptcha: Button

    private lateinit var mEdtName: EditText
    private lateinit var mEdtAge: EditText

    private lateinit var mBtnRegister: Button
    private lateinit var mProbarRegister: ProgressBar

    private val authRepository = AuthRepository()
    private var registrationToken: String? = null
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        registrationToken = intent.getStringExtra(EXTRA_REGISTRATION_TOKEN)

        // mTitleView
        mTitleView = findViewById(R.id.tw_register)
        mTitleView.setTitle(getString(R.string.txt_register)) // 设置标题为“注册”

        // mBtnGotoLogin
        mBtnGotoLogin = findViewById(R.id.btn_register_gotoLogin)
        mBtnGotoLogin.setOnClickListener {
            finish() // 去登录，直接结束当前Activity
        }

        // mEdtPhoneNumber
        mEdtPhoneNumber = findViewById(R.id.edtTxt_register_phoneNumber)
        mIvPhoneNumber = findViewById(R.id.iv_register_phoneNumber)
        mBtnClearPhoneNumber = findViewById(R.id.btn_register_clearPhoneNumber)
        BaseLoginActivity.edtTxtEvent(
            mEdtPhoneNumber,
            BaseLoginActivity.PHONE_NUMBER,
            mIvPhoneNumber,
            mBtnClearPhoneNumber
        )
        intent.getStringExtra(EXTRA_PHONE)?.let { mEdtPhoneNumber.setText(it) }

        // region mEdtCaptcha
        mEdtCaptcha = findViewById(R.id.edtTxt_register_captcha)
        mIvCaptcha = findViewById(R.id.iv_register_captcha)
        mBtnClearCaptcha = findViewById(R.id.btn_register_clearCaptcha)
        BaseLoginActivity.edtTxtEvent(
            mEdtCaptcha,
            BaseLoginActivity.CAPTCHA,
            mIvCaptcha,
            mBtnClearCaptcha
        )

        mBtnSendCaptcha = findViewById(R.id.btn_register_sendCaptcha)
        mEdtName = findViewById(R.id.edtTxt_register_name)
        mEdtAge = findViewById(R.id.edtTxt_register_age)
        mBtnRegister = findViewById(R.id.btn_register)
        mProbarRegister = findViewById(R.id.proBar_register)
        mBtnSendCaptcha.setOnClickListener {
            // 发送注册验证码
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            if (SyntaxCheckUtils.isPhoneNumber(this, phoneNumber)) {
                sendCaptcha(phoneNumber)
            }
        }
        // endregion

        // mBtnRegister
        mBtnRegister.setOnClickListener {
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            val captcha = mEdtCaptcha.text.toString().trim()
            val name = mEdtName.text.toString().trim()
            val age = mEdtAge.text.toString().trim().toIntOrNull()
            when {
                // 从登录页带注册令牌进入时，验证码已校验过，无需再次填写
                registrationToken == null && captcha.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_captcha_empty)
                )
                name.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_name_empty)
                )
                age == null || age !in 1..120 -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_age_invalid)
                )
                SyntaxCheckUtils.isPhoneNumber(this, phoneNumber) -> register(phoneNumber, captcha, name, age)
            }
        }
    }

    private fun sendCaptcha(phoneNumber: String) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val result = authRepository.sendSms(phoneNumber, SmsPurpose.REGISTER)
                setLoading(false)
                ToastUtils.showShortCenter(this@RegisterActivity, getString(R.string.txt_sent))
                result.debugCode?.let { code ->
                    mEdtCaptcha.setText(code)
                    ToastUtils.showShortCenter(
                        this@RegisterActivity,
                        getString(R.string.msg_debugCode, code)
                    )
                }
                CountDownTimerUtils(
                    this@RegisterActivity,
                    mBtnSendCaptcha,
                    resources.getInteger(R.integer.captchaCountdown_ms).toLong(),
                    resources.getInteger(R.integer.countdownInterval_ms).toLong()
                ).start()
            } catch (e: ApiException) {
                setLoading(false)
                ToastUtils.showShortCenter(
                    this@RegisterActivity,
                    e.message ?: getString(R.string.txt_captchaSendFailed)
                )
            }
        }
    }

    private fun register(phoneNumber: String, captcha: String, name: String, age: Int) {
        setLoading(true)
        lifecycleScope.launch {
            try {
                // 登录页已校验过验证码时会直接携带注册令牌
                val token = registrationToken ?: authRepository
                    .verifySms(phoneNumber, captcha, SmsPurpose.REGISTER)
                    .registrationToken
                    ?: throw ApiException(getString(R.string.txt_registerFailed))

                val session = authRepository.register(token, name, age, "UNKNOWN")
                setLoading(false)
                ToastUtils.showShortCenter(
                    this@RegisterActivity,
                    getString(R.string.txt_registerSuccessfully_login)
                )
                LoginUtils.startHomepageActivity(this@RegisterActivity)
                finish() // 成功跳转之后销毁当前页面
            } catch (e: ApiException) {
                setLoading(false)
                ToastUtils.showShortCenter(
                    this@RegisterActivity,
                    e.message ?: getString(R.string.txt_registerFailed)
                )
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        mProbarRegister.visibility = if (loading) View.VISIBLE else View.GONE
        mBtnRegister.isEnabled = !loading
        mBtnSendCaptcha.isEnabled = !loading
    }
    // endregion
}
