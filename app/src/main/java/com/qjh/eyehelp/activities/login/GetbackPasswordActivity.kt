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
 * 找回密码Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class GetbackPasswordActivity : BaseActivity() {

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

    private lateinit var mEdtNewPwd: EditText
    private lateinit var mIvNewPwd: ImageView
    private lateinit var mBtnClearNewPwd: Button
    private lateinit var mBtnShowNewPwd: Button

    private lateinit var mEdtConfirmNewPwd: EditText
    private lateinit var mIvConfirmNewPwd: ImageView
    private lateinit var mBtnClearConfirmNewPwd: Button
    private lateinit var mBtnShowConfirmNewPwd: Button

    private lateinit var mBtnSubmit: Button
    private lateinit var mProbarGetbackPwd: ProgressBar
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_getback_password)

        // mTitleView
        mTitleView = findViewById(R.id.tw_getbackPwd)
        mTitleView.setTitle(getString(R.string.txt_getbackPassword)) // 设置标题为“找回密码”

        // mBtnGotoLogin
        mBtnGotoLogin = findViewById(R.id.btn_getbackPwd_gotoLogin)
        mBtnGotoLogin.setOnClickListener {
            finish() // 去登录，直接结束当前Activity
        }

        // mEdtPhoneNumber
        mEdtPhoneNumber = findViewById(R.id.edtTxt_getbackPwd_phoneNumber)
        mIvPhoneNumber = findViewById(R.id.iv_getbackPwd_phoneNumber)
        mBtnClearPhoneNumber = findViewById(R.id.btn_getbackPwd_clearPhoneNumber)
        BaseLoginActivity.edtTxtEvent(
            mEdtPhoneNumber,
            BaseLoginActivity.PHONE_NUMBER,
            mIvPhoneNumber,
            mBtnClearPhoneNumber,
            null
        )

        // region mEdtCaptcha
        mEdtCaptcha = findViewById(R.id.edtTxt_getbackPwd_captcha)
        mIvCaptcha = findViewById(R.id.iv_getbackPwd_captcha)
        mBtnClearCaptcha = findViewById(R.id.btn_getbackPwd_clearCaptcha)
        BaseLoginActivity.edtTxtEvent(
            mEdtCaptcha,
            BaseLoginActivity.CAPTCHA,
            mIvCaptcha,
            mBtnClearCaptcha,
            null
        )

        mBtnSendCaptcha = findViewById(R.id.btn_getbackPwd_sendCaptcha)
        mEdtNewPwd = findViewById(R.id.edtTxt_getbackPwd_newPassword)
        mBtnSubmit = findViewById(R.id.btn_getbackPwd_submit)
        mProbarGetbackPwd = findViewById(R.id.proBar_getbackPassword)
        mBtnSendCaptcha.setOnClickListener {
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            if (SyntaxCheckUtils.isPhoneNumber(this, phoneNumber)) {
                // 手机号格式正确，使用CaptchaSenderUtil来发送验证码
                CaptchaSenderUtils.setView(
                    this,
                    mBtnSendCaptcha,
                    mBtnSubmit,
                    mEdtPhoneNumber,
                    mEdtCaptcha,
                    mEdtNewPwd,
                    mProbarGetbackPwd
                )
                CaptchaSenderUtils.initEventHandler()
                CaptchaSenderUtils.sendCaptcha(phoneNumber)
            }
        }
        // endregion

        // mEdtNewPwd
        mIvNewPwd = findViewById(R.id.iv_getbackPwd_newPassword)
        mBtnClearNewPwd = findViewById(R.id.btn_getbackPwd_clearNewPassword)
        mBtnShowNewPwd = findViewById(R.id.btn_getbackPwd_showNewPassword)
        BaseLoginActivity.edtTxtEvent(
            mEdtNewPwd,
            BaseLoginActivity.PASSWORD,
            mIvNewPwd,
            mBtnClearNewPwd,
            mBtnShowNewPwd
        )

        // ly_confirmNewPassword
        mEdtConfirmNewPwd = findViewById(R.id.edtTxt_getbackPwd_confirmNewPassword)
        mIvConfirmNewPwd = findViewById(R.id.iv_getbackPwd_confirmNewPassword)
        mBtnClearConfirmNewPwd = findViewById(R.id.btn_getbackPwd_clearConfirmNewPassword)
        mBtnShowConfirmNewPwd = findViewById(R.id.btn_getbackPwd_showConfirmNewPassword)
        BaseLoginActivity.edtTxtEvent(
            mEdtConfirmNewPwd,
            BaseLoginActivity.CONFIRM_PASSWORD,
            mIvConfirmNewPwd,
            mBtnClearConfirmNewPwd,
            mBtnShowConfirmNewPwd
        )

        // mBtnSubmit
        mBtnSubmit.setOnClickListener {
            // 找回密码
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            val captcha = mEdtCaptcha.text.toString().trim()
            val newPassword = mEdtNewPwd.text.toString().trim()
            val confirmNewPassword = mEdtConfirmNewPwd.text.toString().trim()
            when {
                captcha.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_captcha_empty)
                )
                newPassword.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_newPassword_empty)
                )
                newPassword.length < 6 -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_password_6)
                )
                confirmNewPassword.isEmpty() -> ToastUtils.showShortCenter(
                    this, getString(R.string.enterTips_confirmPassword_empty)
                )
                confirmNewPassword != newPassword -> ToastUtils.showShortCenter(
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