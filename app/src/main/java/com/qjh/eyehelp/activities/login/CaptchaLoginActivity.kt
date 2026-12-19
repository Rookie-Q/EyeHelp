package com.qjh.eyehelp.activities.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.utils.login.CaptchaSenderUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import com.qjh.eyehelp.utils.login.SyntaxCheckUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleView

/**
 * 验证码登录Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class CaptchaLoginActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTitleView: TitleView
    private lateinit var mBtnRegister: Button
    private lateinit var mBtnPwdLogin: Button

    private lateinit var mEdtPhoneNumber: EditText
    private lateinit var mIvPhoneNumber: ImageView
    private lateinit var mBtnClearPhoneNumber: Button

    private lateinit var mEdtCaptcha: EditText
    private lateinit var mIvCaptcha: ImageView
    private lateinit var mBtnClearCaptcha: Button
    private lateinit var mBtnSendCaptcha: Button

    private lateinit var mBtnLogin: Button
    private lateinit var mProbarCaptchaLogin: ProgressBar
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_captcha)

        // mTitleView
        mTitleView = findViewById(R.id.tw_captchaLogin)
        mTitleView.setTitle(getString(R.string.txt_login)) // 设置标题为“登录”

        // mBtnRegister
        mBtnRegister = findViewById(R.id.btn_captchaLogin_register)
        mBtnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent) // 打开“注册”界面
        }

        // mBtnPwdLogin
        /**
         * 密码登录
         * FRONT_ACTIVITY: 上层Activity
         * 若FRONT_ACTIVITY = LOGIN_PASSWORD
         * 则“密码登录”直接结束当前Activity即可，返回到上层的PasswordLoginActivity
         */
        mBtnPwdLogin = findViewById(R.id.btn_passwordLogin)
        mBtnPwdLogin.setOnClickListener {
            val frontActivity: String? = intent.getStringExtra(MyApplication.FRONT_ACTIVITY)
            if (frontActivity == MyApplication.LOGIN_PASSWORD) {
                finish() // 上层Activity为PasswordLoginActivity，直接返回
            } else {
                // 否则新建一个PasswordLoginActivity
                val intent = Intent(this, PasswordLoginActivity::class.java)
                intent.putExtra(
                    MyApplication.FRONT_ACTIVITY,
                    MyApplication.LOGIN_CAPTCHA
                ) // 传递frontActivity参数为LOGIN_CAPTCHA
                startActivity(intent)
            }
        }

        // mEdtPhoneNumber
        mEdtPhoneNumber = findViewById(R.id.edtTxt_captchaLogin_phoneNumber)
        mIvPhoneNumber = findViewById(R.id.iv_captchaLogin_phoneNumber)
        mBtnClearPhoneNumber = findViewById(R.id.btn_captchaLogin_clearPhoneNumber)
        BaseLoginActivity.edtTxtEvent(
            mEdtPhoneNumber,
            BaseLoginActivity.PHONE_NUMBER,
            mIvPhoneNumber,
            mBtnClearPhoneNumber,
            null
        )

        // region mEdtCaptcha
        mEdtCaptcha = findViewById(R.id.edtTxt_captchaLogin_captcha)
        mIvCaptcha = findViewById(R.id.iv_captchaLogin_captcha)
        mBtnClearCaptcha = findViewById(R.id.btn_captchaLogin_clearCaptcha)
        BaseLoginActivity.edtTxtEvent(
            mEdtCaptcha,
            BaseLoginActivity.CAPTCHA,
            mIvCaptcha,
            mBtnClearCaptcha,
            null
        )

        // 发送验证码
        mBtnSendCaptcha = findViewById(R.id.btn_captchaLogin_sendCaptcha)
        mBtnLogin = findViewById(R.id.btn_captchaLogin_login)
        mProbarCaptchaLogin = findViewById(R.id.proBar_captchaLogin)
        mBtnSendCaptcha.setOnClickListener {
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            if (SyntaxCheckUtils.isPhoneNumber(this, phoneNumber)) {
                // 手机号格式正确，使用CaptchaSenderUtil来发送验证码
                CaptchaSenderUtils.setView(
                    this,
                    mBtnSendCaptcha,
                    mBtnLogin,
                    mEdtPhoneNumber,
                    mEdtCaptcha,
                    null,
                    mProbarCaptchaLogin
                )
                CaptchaSenderUtils.initEventHandler()
                CaptchaSenderUtils.sendCaptcha(phoneNumber)
            }
        }
        // endregion

        // mBtnLogin 验证码登录
        mBtnLogin.setOnClickListener {
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            val captcha = mEdtCaptcha.text.toString().trim()
            when {
                captcha.isEmpty() -> ToastUtils.showShortCenter(
                    this,
                    getString(R.string.enterTips_captcha_empty)
                )
                SyntaxCheckUtils.isPhoneNumber(this, phoneNumber) -> {
                    CaptchaSenderUtils.verifyCaptcha(phoneNumber, captcha) // 判断验证码是否正确
                }
            }
        }
    }

    override fun onDestroy() {
        CaptchaSenderUtils.unregisterEventHandler() // 使用完EventHandler需注销，否则可能出现内存泄漏
        super.onDestroy()
    }

    override fun onBackPressed() {
        LoginUtils.onBackPressed(this) // 按两下Back键才退出
    }
    // endregion
}