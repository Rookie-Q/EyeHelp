package com.qjh.eyehelp.utils.login

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import cn.smssdk.EventHandler
import cn.smssdk.SMSSDK
import com.mob.MobSDK
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.login.RegisterActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.CountDownTimerUtils
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ImageUtils
import com.qjh.eyehelp.utils.ToastUtils

/**
 * 发送手机验证码工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
@SuppressLint("StaticFieldLeak")
object CaptchaSenderUtils {

    // region Attributes
    private lateinit var mContext: BaseActivity
    private lateinit var mCaptchaBtn: Button            // 发送验证码的按钮
    private lateinit var mVerifyBtn: Button             // 验证验证码的按钮
    private lateinit var mPhoneNumberEdtTxt: EditText   // 填写手机号的文本框
    private lateinit var mCaptchaEdtTxt: EditText       // 填写验证码的文本框
    private var mPasswordEdtTxt: EditText? = null       // 填写密码的文本框

    private lateinit var mHandler: Handler
    private lateinit var mEventHandler: EventHandler
    private var isEventHandlerInit = false              // mEventHandler是否已经初始化
    private var isCaptchaSent = false                   // 为防止未发送验证码便登录的状况，登录时检查是否已发送验证码

    private lateinit var mProgressBar: ProgressBar      // 进度条
    // endregion

    // region Functions
    /**
     * 接口调用步骤：
     * 为保证您的在集成MobSDK之后，能够满足工信部相关合规要求，您应确保在App安装后首次冷启动时，
     * 在用户阅读您的《隐私政策》并取得用户授权之后，调用提交隐私协议函数MobSDK.submitPolicyGrantResult提交隐私协议。
     * 反之，如果用户不同意《隐私政策》授权，则不能调用MobSDK.submitPolicyGrantResult提交隐私协议。
     * 回传用户隐私授权结果，见https://www.mob.com/wiki/detailed?wiki=127&id=23
     */
    init {
        @Suppress("DEPRECATION")
        MobSDK.submitPolicyGrantResult(true, null)
    }

    /**
     * 初始化成员变量（需要发送验证码所使用的界面）
     * @param context           调用的Activity
     * @param captchaBtn        发送验证码的按钮
     * @param verifyBtn         验证验证码的按钮
     * @param phoneNumberEdtTxt 填写手机号的文本框
     * @param passwordEdtTxt    填写密码的文本框
     * @param progressBar       等待时的进度条
     */
    fun setView(
        context: BaseActivity, captchaBtn: Button, verifyBtn: Button,
        phoneNumberEdtTxt: EditText, captchaEdtTxt: EditText,
        passwordEdtTxt: EditText?, progressBar: ProgressBar
    ) {
        mContext = context
        mCaptchaBtn = captchaBtn
        mVerifyBtn = verifyBtn
        mPhoneNumberEdtTxt = phoneNumberEdtTxt
        mCaptchaEdtTxt = captchaEdtTxt
        mPasswordEdtTxt = passwordEdtTxt
        mProgressBar = progressBar
    }

    /**
     * 处理短信发送与回调
     */
    fun initEventHandler() {
        mHandler = object : Handler(Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) {
                hideProgressBar()

                val event = msg.arg1
                val result = msg.arg2
                val data = msg.obj

                when (result) {
                    SMSSDK.RESULT_COMPLETE -> // 短信注册成功
                        when (event) {
                            SMSSDK.EVENT_GET_VERIFICATION_CODE -> {
                                isCaptchaSent = true // 已发送验证码
                                ToastUtils.showShortCenter(
                                    mContext,
                                    mContext.getString(R.string.txt_sent)
                                )
                                // 倒计时后可再次获取验证码
                                val mCountDownTimerUtils =
                                    CountDownTimerUtils(
                                        mContext,
                                        mCaptchaBtn,
                                        mContext.resources.getInteger(R.integer.captchaCountdown_ms).toLong(),
                                        mContext.resources.getInteger(R.integer.countdownInterval_ms).toLong()
                                    )
                                mCountDownTimerUtils.start()
                            }
                            SMSSDK.EVENT_SUBMIT_VERIFICATION_CODE -> {
                                // 提交验证码成功
                                when {
                                    msg.what == 0 ->
                                        captchaLogin() // 验证码登录界面调用
                                    msg.what == 1 ->
                                        register() // 注册界面调用
                                    msg.what == 2 ->
                                        getBackPassword() // 找回密码界面调用
                                }
                            }
                            else -> (data as Throwable).printStackTrace()
                        }
                    SMSSDK.RESULT_ERROR -> {
                        // 失败回调
                        if (!isCaptchaSent) {
                            // 未发送验证码便登录
                            ToastUtils.showShortCenter(
                                mContext,
                                mContext.getString(R.string.txt_captchaNotSent)
                            )
                        } else {
                            val throwableData = (data as Throwable)
                            throwableData.printStackTrace()

                            if (throwableData.message != null) {
                                val status = throwableData.message!!.drop(10).take(3)
                                if (status == "468") { // 错误码468，见网站文档
                                    ToastUtils.showShortCenter(
                                        mContext,
                                        mContext.getString(R.string.txt_captchaError)
                                    )
                                } else {
                                    ToastUtils.showShortCenter(
                                        mContext,
                                        mContext.getString(R.string.txt_captchaSendFailed)
                                    )
                                }
                            }
                        }
                    }
                    else -> { // 其他失败回调
                        ToastUtils.showShortCenter(
                            mContext,
                            mContext.getString(R.string.txt_captchaSendFailed)
                        )
                        (data as Throwable).printStackTrace()
                    }
                }
            }
        }

        mEventHandler = object : EventHandler() {
            override fun afterEvent(event: Int, result: Int, data: Any?) {
                // TODO 此处为子线程！不可直接处理UI线程！处理后续操作需传到主线程中操作！
                // 将结果发送给mHandler
                val activityName = mContext.getSimpleName()

                val msg = Message()
                when (activityName) {
                    // ***当对应Activity修改时，会导致不一致！！！
                    "CaptchaLoginActivity" -> msg.what = 0      // 0 代表验证码登录
                    "RegisterActivity" -> msg.what = 1          // 1 代表注册
                    "GetbackPasswordActivity" -> msg.what = 2   // 2 代表找回密码
                    else -> msg.what = 0                        // 其他默认为0
                }

                msg.arg1 = event
                msg.arg2 = result
                msg.obj = data
                mHandler.sendMessage(msg)
            }
        }

        SMSSDK.registerEventHandler(mEventHandler) // 注册短信回调
        isEventHandlerInit = true
    }

    /**
     * 向手机发送验证码，“86”为手机国家区号为中国大陆
     * @param phoneNumber 需要发送验证码的手机号
     */
    fun sendCaptcha(phoneNumber: String) {
        showProgressBar()
        SMSSDK.getVerificationCode("86", phoneNumber)
    }

    /**
     * 验证验证码的正确性
     * @param phoneNumber   发送验证码的手机号
     * @param captcha       提交的验证码
     */
    fun verifyCaptcha(phoneNumber: String, captcha: String) {
        showProgressBar()
        SMSSDK.submitVerificationCode("86", phoneNumber, captcha)
    }

    fun unregisterEventHandler() {
        // 使用完EventHandler需注销，否则可能出现内存泄漏
        if (isEventHandlerInit) {
            SMSSDK.unregisterEventHandler(mEventHandler)
        }
    }

    /**
     * 验证码登录，调用前需对phoneNumber和captcha进行语法检验
     */
    private fun captchaLogin() {
        // 基本语法检查通过后，进行数据库账户匹配检查
        val dbHelper =
            MySQLiteOpenHelper(
                mContext,
                mContext.getString(R.string.app_database_name),
                mContext.resources.getInteger(R.integer.app_database_version)
            )
        val db = dbHelper.writableDatabase

        // phoneNumber在CaptchaLoginActivity中已检验
        val phoneNumber = mPhoneNumberEdtTxt.text.toString().trim()

        if (!dbHelper.isUserExists(db, phoneNumber)) {
            // 用户不存在，是否注册
            AlertDialog.Builder(mContext).apply {
                setTitle(mContext.getString(R.string.txt_register))
                setMessage(mContext.getString(R.string.msg_register))
                setCancelable(false)
                setPositiveButton(mContext.getString(R.string.txt_ok)) { _, _ ->
                    // 确认注册，打开注册界面
                    val intent = Intent(mContext, RegisterActivity::class.java)
                    mContext.startActivity(intent)

                    // 注册完成后清空文本框
                    mPhoneNumberEdtTxt.text.clear()
                    mCaptchaEdtTxt.text.clear()
                }
                setNegativeButton(mContext.getString(R.string.txt_cancel), null)
                show()
            }
        } else {
            // 用户存在，直接登录
            val myApplication = mContext.applicationContext as MyApplication
            myApplication.setLoginState(mContext, true, phoneNumber)
            LoginUtils.startHomepageActivity(mContext) // 打开主页
            ToastUtils.showShortCenter(
                mContext,
                mContext.getString(R.string.tips_loginSuccessfully)
            )
            mContext.finish() // 成功跳转之后销毁当前页面
        }
    }

    /**
     * 注册，调用前需对phoneNumber和password进行语法检验
     */
    private fun register() {
        // 基本语法检查通过，进行数据库账户匹配检查
        val dbHelper =
            MySQLiteOpenHelper(
                mContext,
                mContext.getString(R.string.app_database_name),
                mContext.resources.getInteger(R.integer.app_database_version)
            )
        val db = dbHelper.writableDatabase

        // phoneNumber和password在RegisterActivity中已检验
        val phoneNumber = mPhoneNumberEdtTxt.text.toString().trim()
        val password = mPasswordEdtTxt!!.text.toString().trim()

        if (dbHelper.isUserExists(db, phoneNumber)) {
            // 用户已存在，去登录
            AlertDialog.Builder(mContext).apply {
                setTitle(mContext.getString(R.string.txt_login))
                setMessage(mContext.getString(R.string.msg_login))
                setCancelable(false)
                setPositiveButton(mContext.getString(R.string.txt_ok)) { _, _ ->
                    mContext.finish() // 确认登录，结束当前Activity，回到上层登录Activity
                }
                setNegativeButton(mContext.getString(R.string.txt_cancel), null)
                show()
            }
        } else {
            // 用户不存在，可以注册
            val userId = dbHelper.insertUser(db, phoneNumber, password)
            if (userId != -1) {
                // 注册成功，插入一条系统欢迎消息
                val welcomeMsg = com.qjh.eyehelp.bean.Message(
                    -1, // 会自增，插入时无需插入id
                    mContext.getString(R.string.msgType_systemNotification),
                    mContext.getString(R.string.msgTitle_welcome),
                    mContext.getString(R.string.msgContent_welcome),
                    mContext.getString(R.string.msgState_read),
                    1, // EyeHelp在User表中的id
                    userId,
                    ImageUtils.getImgByte(
                        mContext,
                        R.drawable.bg_eyehelp_logo
                    ),
                    DateTimeUtils.getFormattedDateTime()
                )
                dbHelper.insertMessage(db, welcomeMsg)

                ToastUtils.showShortCenter(
                    mContext,
                    mContext.getString(R.string.txt_registerSuccessfully)
                )
                // 延迟3S返回登录界面
                mHandler.postDelayed({
                    mContext.finish() // 成功跳转之后销毁当前页面
                }, 3000)
            } else {
                // 注册失败
                ToastUtils.showShortCenter(
                    mContext,
                    mContext.getString(R.string.txt_registerFailed)
                )
            }
        }
    }

    /**
     * 找回密码，调用前需对phoneNumber和password进行语法检验
     */
    private fun getBackPassword() {
        // 基本语法检查通过，进行数据库账户匹配检查
        val dbHelper =
            MySQLiteOpenHelper(
                mContext,
                mContext.getString(R.string.app_database_name),
                mContext.resources.getInteger(R.integer.app_database_version)
            )
        val db = dbHelper.writableDatabase

        // phoneNumber和password在GetbackPasswordActivity中已检验
        val phoneNumber = mPhoneNumberEdtTxt.text.toString().trim()
        val password = mPasswordEdtTxt!!.text.toString().trim()

        if (!dbHelper.isUserExists(db, phoneNumber)) {
            // 用户不存在
            ToastUtils.showShortCenter(
                mContext,
                mContext.getString(R.string.txt_userNotFound)
            )
        } else {
            // 用户存在，所以oldPassword不为null
            val oldPassword = dbHelper.getUserPassword(db, phoneNumber)
            if (password == oldPassword!!) {
                // 新旧密码相同
                ToastUtils.showShortCenter(
                    mContext,
                    mContext.getString(R.string.txt_samePassword)
                )
            } else {
                // 修改数据库中用户密码
                if (dbHelper.updateUserPassword(db, phoneNumber, password)) {
                    ToastUtils.showShortCenter(
                        mContext,
                        mContext.getString(R.string.txt_passwordChangedSuccessfully)
                    )
                    // 延迟3S返回登录界面
                    mHandler.postDelayed({
                        mContext.finish() // 成功跳转之后销毁当前页面
                    }, 3000)
                }
            }
        }
    }

    private fun showProgressBar() {
        mProgressBar.visibility = View.VISIBLE
    }

    private fun hideProgressBar() {
        mProgressBar.visibility = View.GONE
    }
    // endregion
}