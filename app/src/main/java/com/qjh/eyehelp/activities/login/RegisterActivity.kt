package com.qjh.eyehelp.activities.login

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.CaptchaSenderUtils
import com.qjh.eyehelp.utils.login.SyntaxCheckUtils
import com.qjh.eyehelp.view.TitleView

/**
 * 注册Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class RegisterActivity : BaseActivity() {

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

    private lateinit var mEdtPwd: EditText
    private lateinit var mIvPwd: ImageView
    private lateinit var mBtnClearPwd: Button
    private lateinit var mBtnShowPwd: Button

    private lateinit var mEdtConfirmPwd: EditText
    private lateinit var mIvConfirmPwd: ImageView
    private lateinit var mBtnClearConfirmPwd: Button
    private lateinit var mBtnShowConfirmPwd: Button

    private lateinit var mBtnRegister: Button
    private lateinit var mProbarRegister: ProgressBar
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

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
            mBtnClearPhoneNumber,
            null
        )

        // region mEdtCaptcha
        mEdtCaptcha = findViewById(R.id.edtTxt_register_captcha)
        mIvCaptcha = findViewById(R.id.iv_register_captcha)
        mBtnClearCaptcha = findViewById(R.id.btn_register_clearCaptcha)
        BaseLoginActivity.edtTxtEvent(
            mEdtCaptcha,
            BaseLoginActivity.CAPTCHA,
            mIvCaptcha,
            mBtnClearCaptcha,
            null
        )

        mBtnSendCaptcha = findViewById(R.id.btn_register_sendCaptcha)
        mEdtPwd = findViewById(R.id.edtTxt_register_password)
        mBtnRegister = findViewById(R.id.btn_register)
        mProbarRegister = findViewById(R.id.proBar_register)
        mBtnSendCaptcha.setOnClickListener {
            // 发送验证码
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            if (SyntaxCheckUtils.isPhoneNumber(this, phoneNumber)) {
                // 手机号格式正确，使用CaptchaSenderUtil来发送验证码
                CaptchaSenderUtils.setView(
                    this,
                    mBtnSendCaptcha,
                    mBtnRegister,
                    mEdtPhoneNumber,
                    mEdtCaptcha,
                    mEdtPwd,
                    mProbarRegister
                )
                CaptchaSenderUtils.initEventHandler()
                CaptchaSenderUtils.sendCaptcha(phoneNumber)
            }
        }
        // endregion

        // mEdtPwd
        mIvPwd = findViewById(R.id.iv_register_password)
        mBtnClearPwd = findViewById(R.id.btn_register_clearPassword)
        mBtnShowPwd = findViewById(R.id.btn_register_showPassword)
        BaseLoginActivity.edtTxtEvent(
            mEdtPwd,
            BaseLoginActivity.PASSWORD,
            mIvPwd,
            mBtnClearPwd,
            mBtnShowPwd
        )

        // mEdtConfirmPwd
        mEdtConfirmPwd = findViewById(R.id.edtTxt_register_confirmPassword)
        mIvConfirmPwd = findViewById(R.id.iv_register_confirmPassword)
        mBtnClearConfirmPwd = findViewById(R.id.btn_register_clearConfirmPassword)
        mBtnShowConfirmPwd = findViewById(R.id.btn_register_showConfirmPassword)
        BaseLoginActivity.edtTxtEvent(
            mEdtConfirmPwd,
            BaseLoginActivity.CONFIRM_PASSWORD,
            mIvConfirmPwd,
            mBtnClearConfirmPwd,
            mBtnShowConfirmPwd
        )

        // mBtnRegister
        mBtnRegister = findViewById(R.id.btn_register)
        mBtnRegister.setOnClickListener {
            // 注册
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            val captcha = mEdtCaptcha.text.toString().trim()
            val password = mEdtPwd.text.toString().trim()
            val confirmPassword = mEdtConfirmPwd.text.toString().trim()
            when {
                captcha.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_captcha_empty)
                )
                password.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_password_empty)
                )
                password.length < 6 -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_password_6)
                )
                confirmPassword.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_confirmPassword_empty)
                )
                confirmPassword != password -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_passwordInconsistency)
                )
                SyntaxCheckUtils.isPhoneNumber(this, phoneNumber) -> { // 验证手机号格式
                    CaptchaSenderUtils.verifyCaptcha(phoneNumber, captcha) // 验证码是否正确
                }
            }
        }
    }

    override fun onDestroy() {
        CaptchaSenderUtils.unregisterEventHandler() // 使用完EventHandler需注销，否则可能出现内存泄漏
        super.onDestroy()
    }
    // endregion
}