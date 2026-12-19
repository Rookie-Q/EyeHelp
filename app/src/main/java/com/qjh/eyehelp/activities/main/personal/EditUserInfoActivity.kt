package com.qjh.eyehelp.activities.main.personal

import android.os.Bundle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.UserInfoAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.personal.UserInfo
import com.qjh.eyehelp.view.TitleBackView

/**
 * 编辑用户个人信息Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class EditUserInfoActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTbv: TitleBackView
    private lateinit var mRvUserInfo: RecyclerView
    private val itemNameList = ArrayList<String>()
    private val userInfoList = ArrayList<UserInfo>()
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_user_info)

        // mTbv
        mTbv = findViewById(R.id.tbv_editUserInfo)
        mTbv.setTitle(getString(R.string.txt_personalInfo)) // 设置标题为“个人信息”

        // mRvUserInfo
        mRvUserInfo = findViewById(R.id.rv_userInfo)
        // 添加Android自带的分割线
        mRvUserInfo.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        initUserInfo() // 初始化用户信息
        val layoutManager = LinearLayoutManager(this)
        mRvUserInfo.layoutManager = layoutManager
        val adapter = UserInfoAdapter(this, itemNameList, userInfoList)
        mRvUserInfo.adapter = adapter
    }

    private fun initUserInfo() {
        val myApplication = this.applicationContext as MyApplication
        val loginUser = myApplication.getLoginUser()
        /**
         * 可添加“修改头像”功能，但要在Adapter中添加响应事件
         * // 头像
         * itemNameList.add("avatar")
         * userInfoItemList.add(UserInfo(getString(R.string.txt_avatar),""))
         */
        // 姓名
        itemNameList.add("name") // 因为字符资源（如txt_name）是不定的，因此需用固定的标签（name）来索引
        userInfoList.add(UserInfo(getString(R.string.txt_name), loginUser.name))
        // 年龄
        itemNameList.add("age")
        userInfoList.add(UserInfo(getString(R.string.txt_age), loginUser.age.toString()))
        // 性别
        itemNameList.add("sex")
        userInfoList.add(UserInfo(getString(R.string.txt_sex), loginUser.sex))
        // 手机号码
        itemNameList.add("phoneNumber")
        userInfoList.add(UserInfo(getString(R.string.txt_phoneNumber), loginUser.phoneNumber))
        // 密码
        itemNameList.add("password")
        userInfoList.add(UserInfo(getString(R.string.txt_password), loginUser.password))
        // 地址
        itemNameList.add("address")
        userInfoList.add(UserInfo(getString(R.string.txt_address), loginUser.address))
    }
    // endregion
}