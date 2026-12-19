package com.qjh.eyehelp.application

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.ClockInTask
import com.qjh.eyehelp.bean.User
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.ToastUtils
import kotlin.concurrent.thread

/**
 * 自定义Application，用于存放全局数据
 * @author  qjh
 * @date    2022-01-01
 */
class MyApplication : Application() {

    companion object {

        /* isFirstInstall */
        private const val IS_FIRST_INSTALL = "isFirstInstall"

        /* LoginUser */
        private const val IS_LOGIN = "isLogin"
        private const val LOGIN_PHONE_NUMBER = "loginPhoneNumber"

        /* Login */
        const val FRONT_ACTIVITY = "frontActivity"
        const val LOGIN_CAPTCHA = "captchaLogin"
        const val LOGIN_PASSWORD = "passwordLogin"

        /* Handler */
        // 更新PersonalFragment的UI
        private const val CODE_UPDATE_LOGIN_USER_UI = 99
        // 更新EditUserInfoActivity的UI
        private const val CODE_UPDATE_USER_INFO_UI = 98

        /* DataCollection */
        const val APPOINTMENT_TYPE = "appointmentType"
        const val APPOINTMENT_DATA_COLLECTION = "dataCollection"

        /* 中药配伍 */
        const val PRESCRIPTION_TYPE_RECOMMENDED = "recommended"
        const val PRESCRIPTION_TYPE_OTHERS = "others"

        /* 近视预测 */
        private lateinit var conditionValues: HashMap<String, String>
        const val INITIAL_MYOPIA_AGE = "initialMyopiaAge"
        const val INITIAL_MYOPIA_DEGREE = "initialMyopiaDegree"
        const val MYOPIC_INTERVENTION_MEASURE = "myopicInterventionMeasure"
        const val EYE_BEHAVIOR_HABITS = "eyeBehaviorHabits"

        /* 护眼打卡 */
        const val OK = "ok"
        const val TASK_OPTION = "taskOption"
        const val ADD_TASK = 1
        const val SHOW_TASK = 2
        const val CLOCK_IN_STATE = "clockInState"
        const val CLOCK_IN_STATE_NULL = "noState"
        const val NEW_TASK_LIST = "newTaskList"

        /* 用眼习惯、中药配伍、护眼打卡、近视预测 */
        private const val HAS_TEST = "hasTest"
        private const val LEVEL = "level"

        /* 预约 */
        private const val HAS_NEW_APPOINTMENT = "hasNewAppointment"
    }

    /* 近视预测 */
    fun setConditionValues(values: HashMap<String, String>) {
        conditionValues = values
    }

    /* 近视预测 */
    fun getConditionValues() = conditionValues


    /* 用眼习惯、中药配伍、护眼打卡、近视预测 */
    fun setTestState(context: BaseActivity, t: Boolean, level: String) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(HAS_TEST, t)
        editor.putString(LEVEL, level)
        editor.apply()
    }

    fun getTestState(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getBoolean(HAS_TEST, false)
    }

    fun getTestLevel(context: BaseActivity): String {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getString(LEVEL, "")!!
    }

    /* 预约 */
    fun setNewAppointment(context: BaseActivity, hasNewAppointment: Boolean) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(HAS_NEW_APPOINTMENT, hasNewAppointment)
        editor.apply()
    }

    fun getNewAppointment(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getBoolean(HAS_NEW_APPOINTMENT, false)
    }

    // region isFirstInstall [update 2022-01-01]
    /**
     * 设置安装状态为“非首次安装”
     */
    fun setFirstInstallState(context: BaseActivity) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(IS_FIRST_INSTALL, false)
        editor.apply()
    }

    /**
     * 返回首次安装状态
     * @return [Boolean] true -> 首次安装
     */
    fun getFirstInstallState(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        return prefs.getBoolean(IS_FIRST_INSTALL, true)
    }
    // endregion

    // region LoginUser [update 2022-01-01]
    private var mLoginUser: User? = null // 当前登录的用户

    private fun setLoginUser(loginUser: User) {
        mLoginUser = loginUser
    }

    fun getLoginUser(): User {
        return mLoginUser!!
    }

    private fun getUserByPhoneNumber(context: BaseActivity, phoneNumber: String): User? {
        val dbHelper = MySQLiteOpenHelper(
            context,
            context.getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        val db = dbHelper.writableDatabase
        return dbHelper.getUser(db, phoneNumber)
    }

    /**
     * 设置登录状态，当isLogin为true时，需要phoneNumber
     */
    fun setLoginState(context: BaseActivity, isLogin: Boolean, phoneNumber: String? = null) {
        val editor = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        ).edit()
        editor.putBoolean(IS_LOGIN, isLogin)
        var vaild = false
        if (isLogin && phoneNumber != null && phoneNumber.isNotEmpty()) {
            val user = getUserByPhoneNumber(context, phoneNumber)
            if (user != null) {
                vaild = true
                setLoginUser(user)
            } else { // 需要存储的phoneNumber在数据库中找不到用户
                throw Exception(context.getString(R.string.errorMsg_phoneNumber_notFound_1))
            }
        }
        val temp = if (vaild) phoneNumber else null
        editor.putString(LOGIN_PHONE_NUMBER, temp)
        editor.apply()
    }

    /**
     * 返回登录状态
     * @return [Boolean] true = 已登录 或 上次已有用户登录
     */
    fun getLoginState(context: BaseActivity): Boolean {
        val prefs = context.getSharedPreferences(
            context.getString(R.string.app_datafile_name),
            Context.MODE_PRIVATE
        )
        val isLogin = prefs.getBoolean(IS_LOGIN, false)
        val phoneNumber = prefs.getString(LOGIN_PHONE_NUMBER, null)
        if (isLogin && phoneNumber != null && phoneNumber.isNotEmpty()) {
            // 上次打开应用时，已有用户登录，则令上次用户为当前用户
            val user = getUserByPhoneNumber(context, phoneNumber)
            if (user != null) {
                setLoginUser(user)
                return true
            } else { // 存储的phoneNumber在数据库中找不到用户
                throw Exception(context.getString(R.string.errorMsg_phoneNumber_notFound_2))
            }
        }
        return false
    }
    // endregion

    // region UI [update 2022-01-01]
    // region Handler: use for update UI
    private val mHandler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                CODE_UPDATE_USER_INFO_UI -> resetUserInfoItemViewTxt()
                CODE_UPDATE_LOGIN_USER_UI -> resetUserViewTxt()
            }
        }
    }

    private fun sendMessage(msg: Message) {
        mHandler.sendMessage(msg)
    }
    // endregion

    // region code: updateUserInfoUI
    // 更新activity_edit_user_info.xml布局
    private lateinit var mContext: Context
    private lateinit var mUserInfoItemName: String
    private lateinit var mUserInfoItemValue: String
    private lateinit var mTvUserInfoItemValue: TextView

    /**
     * 绑定用户数据子项的View，便于在用户数据改变时更新UI
     */
    fun setUserInfoItemView(
        context: Context,
        userInfoItemName: String,
        tvUserInfoItemValue: TextView
    ) {
        mContext = context
        mUserInfoItemName = userInfoItemName
        mTvUserInfoItemValue = tvUserInfoItemValue
    }

    /**
     * 更新EditUserInfoActivity的UI
     */
    fun updateUserInfoItem(itemValue: String) {
        thread {
            mUserInfoItemValue = itemValue
            val msg = Message()
            msg.what = CODE_UPDATE_USER_INFO_UI
            sendMessage(msg)
        }
    }

    private fun resetUserInfoItemViewTxt() {
        val result = mUserInfoItemValue
        if (result.isNotEmpty() && result != mTvUserInfoItemValue.text) {
            mTvUserInfoItemValue.text = result
            updateLoginUser(mUserInfoItemName, result)
            ToastUtils.showShortCenter(
                mContext,
                mContext.getString(R.string.txt_changeSuccessfully)
            )
        }
    }
    // endregion

    // region code: updateLoginUserUI
    private lateinit var mTvUsername: TextView // fragment_personal.xml中显示loginUser姓名的View
    private lateinit var mTvPhoneNumber: TextView // fragment_personal.xml中显示loginUser手机号码的View

    /**
     * 将PersonalFragment的用户名View和手机号View绑定，便于更新UI
     */
    fun setLoginUserView(tvUsername: TextView, tvPhoneNumber: TextView) {
        // 在更新PersonalFragment的UI之前需先初始化对应的View
        mTvUsername = tvUsername
        mTvPhoneNumber = tvPhoneNumber
    }

    private fun updateLoginUser(itemName: String, itemValue: String) {
        val dbHelper = MySQLiteOpenHelper(
            mContext, mContext.getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        val db = dbHelper.writableDatabase
        val loginUser = getLoginUser()
        dbHelper.updateUserAttribute(db, loginUser.phoneNumber, itemName, itemValue)

        // 更新loginUser UI
        when (itemName) {
            in "name", "phoneNumber" -> {
                thread {
                    // 更新fragment_personal.xml的UI
                    val msg = Message()
                    msg.what = CODE_UPDATE_LOGIN_USER_UI
                    sendMessage(msg)
                }
            }
        }

        if (itemName == "phoneNumber") {
            // 更新了phoneNumber，只需更新当前loginUser.phoneNumber
            loginUser.phoneNumber = itemValue
        } else {
            // 更新了其他项则从数据库中获取整个User
            setLoginUser(dbHelper.getUser(db, loginUser.phoneNumber)!!) // 刷新正在登录用户的数据
        }
    }

    private fun resetUserViewTxt() {
        // 更新PersonalFragment的UI中的控件的text值
        mTvUsername.text = getLoginUser().name
        val phoneNumber =
            getLoginUser().phoneNumber.substring(0 until 3) + "****" +
                    getLoginUser().phoneNumber.substring(7 until 11)
        mTvPhoneNumber.text = phoneNumber
    }
    // endregion
    // endregion

    // region addClockInTask
    private var firstLoad = false

    fun setFirstLoad(fl: Boolean) {
        firstLoad = fl
    }

    fun getFirstLoad() = firstLoad

    private val addedList = ArrayList<Int>()
//    fun addClockInTask(taskId: Int) {
//        addedList.add(taskId)
//    }

    fun getClockInTask() = addedList
    // endregion
}