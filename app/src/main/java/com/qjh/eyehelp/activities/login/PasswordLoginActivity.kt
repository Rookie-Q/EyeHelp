package com.qjh.eyehelp.activities.login

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import com.qjh.eyehelp.utils.login.SyntaxCheckUtils
import com.qjh.eyehelp.view.TitleView

/**
 * 密码登录Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class PasswordLoginActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTitleView: TitleView
    private lateinit var mBtnCaptchaLogin: Button

    private lateinit var mEdtPhoneNumber: EditText
    private lateinit var mIvPhoneNumber: ImageView
    private lateinit var mBtnClearPhoneNumber: Button

    private lateinit var mEdtPwd: EditText
    private lateinit var mIvPwd: ImageView
    private lateinit var mBtnClearPwd: Button
    private lateinit var mBtnShowPwd: Button

    private lateinit var mBtnLogin: Button
    private lateinit var mBtnRegister: Button
    private lateinit var mBtnForgotPwd: Button
    // endregion

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_password)

        // region mTitleView
        mTitleView = findViewById(R.id.tw_passwordLogin)
        mTitleView.setTitle(getString(R.string.txt_login)) // 设置标题为“登录”
        // endregion

        // region mBtnCaptchaLogin
        /**
         * 验证码登录
         * FRONT_ACTIVITY: 上层Activity
         * 若FRONT_ACTIVITY = LOGIN_CAPTCHA
         * 则“验证码登录”直接结束当前Activity即可，返回到上层的CaptchaLoginActivity
         */
        mBtnCaptchaLogin = findViewById(R.id.btn_captchaLogin)
        mBtnCaptchaLogin.setOnClickListener {
            val frontActivity: String? = intent.getStringExtra(MyApplication.FRONT_ACTIVITY)
            if (frontActivity == MyApplication.LOGIN_CAPTCHA) {
                finish() // 上一层Activity为CaptchaLoginActivity，直接返回
            } else {
                // 否则新建一个CaptchaLoginActivity
                val intent = Intent(this, CaptchaLoginActivity::class.java)
                intent.putExtra(
                    MyApplication.FRONT_ACTIVITY,
                    MyApplication.LOGIN_PASSWORD
                ) // 传递frontActivity参数为LOGIN_PASSWORD
                startActivity(intent)
            }
        }
        // endregion

        // region ly_phoneNumber
        mEdtPhoneNumber = findViewById(R.id.edtTxt_passwordLogin_phoneNumber)
        mIvPhoneNumber = findViewById(R.id.iv_passwordLogin_phoneNumber)
        mBtnClearPhoneNumber = findViewById(R.id.btn_passwordLogin_clearPhoneNumber)
        BaseLoginActivity.edtTxtEvent(
            mEdtPhoneNumber,
            BaseLoginActivity.PHONE_NUMBER,
            mIvPhoneNumber,
            mBtnClearPhoneNumber,
            null
        )
        // endregion

        // region mEdtPwd
        mEdtPwd = findViewById(R.id.edtTxt_passwordLogin_password)
        mIvPwd = findViewById(R.id.iv_passwordLogin_password)
        mBtnClearPwd = findViewById(R.id.btn_passwordLogin_clearPassword)
        mBtnShowPwd = findViewById(R.id.btn_passwordLogin_showPassword)
        BaseLoginActivity.edtTxtEvent(
            mEdtPwd,
            BaseLoginActivity.PASSWORD,
            mIvPwd,
            mBtnClearPwd,
            mBtnShowPwd
        )
        // endregion

        // region mBtnLogin
        mBtnLogin = findViewById(R.id.btn_passwordLogin_login)
        mBtnLogin.setOnClickListener {
            // 密码登录
            val phoneNumber = mEdtPhoneNumber.text.toString().trim()
            val password = mEdtPwd.text.toString().trim()
            if (SyntaxCheckUtils.isPassword(this, password)
                && SyntaxCheckUtils.isPhoneNumber(this, phoneNumber)
            ) {
                // 基本语法检查通过，进行数据库账户匹配检查
                val dbHelper =
                    MySQLiteOpenHelper(
                        this,
                        getString(R.string.app_database_name),
                        resources.getInteger(R.integer.app_database_version)
                    )
                val db = dbHelper.writableDatabase
                if (!dbHelper.isUserExists(db, phoneNumber)) {
                    // 用户不存在，是否注册
                    AlertDialog.Builder(this).apply {
                        setTitle(getString(R.string.txt_register))
                        setMessage(getString(R.string.msg_register))
                        setCancelable(false)
                        setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                            // 确认注册，打开注册界面
                            val intent =
                                Intent(this@PasswordLoginActivity, RegisterActivity::class.java)
                            startActivity(intent)
                            // 注册完成后清空文本框
                            mEdtPhoneNumber.text.clear()
                            mEdtPwd.text.clear()
                        }
                        setNegativeButton(getString(R.string.txt_cancel), null)
                        show()
                    }
                } else {
                    // 用户存在，检验密码正确性
                    val dbPassword = dbHelper.getUserPassword(db, phoneNumber)
                        ?: throw Exception(getString(R.string.errorMsg_pwdNotFoundInDB))
                    if (password != dbPassword) {
                        // 密码不正确
                        ToastUtils.showShortCenter(
                            this,
                            getString(R.string.enterTips_password_incorrect)
                        )
                    } else {
                        // 密码正确，登录成功
                        ToastUtils.showShortCenter(
                            this,
                            getString(R.string.tips_loginSuccessfully)
                        )
                        val myApplication = applicationContext as MyApplication
                        myApplication.setLoginState(this, true, phoneNumber)
                        LoginUtils.startHomepageActivity(this) // 打开主页
                        finish() // 成功跳转之后销毁当前页面
                    }
                }
            }
        }
        // endregion

        // region mBtnRegister
        mBtnRegister = findViewById(R.id.btn_passwordLogin_register)
        mBtnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent) // 打开“注册”界面
        }
        // endregion

        // region mBtnForgotPwd
        mBtnForgotPwd = findViewById(R.id.btn_forgotPassword)
        mBtnForgotPwd.setOnClickListener {
            val intent = Intent(this, GetbackPasswordActivity::class.java)
            startActivity(intent) // 打开“忘记密码”界面
        }
        // endregion
    }
}