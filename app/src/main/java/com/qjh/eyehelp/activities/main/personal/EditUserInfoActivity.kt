package com.qjh.eyehelp.activities.main.personal

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.UserInfoAdapter
import com.qjh.eyehelp.bean.personal.UserInfo
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.data.remote.UserProfile
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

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
    private lateinit var mAdapter: UserInfoAdapter
    private val authRepository = AuthRepository()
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
        val layoutManager = LinearLayoutManager(this)
        mRvUserInfo.layoutManager = layoutManager
        // 仅姓名、年龄、性别可修改，手机号为登录账号只做展示
        mAdapter = UserInfoAdapter(
            this,
            itemNameList,
            userInfoList,
            editableItemNames = setOf("name", "age", "sex"),
        ) { itemName, newValue -> updateUserInfo(itemName, newValue) }
        mRvUserInfo.adapter = mAdapter
        loadUserInfo()
    }

    /**
     * 拉取服务端当前用户资料并渲染。
     */
    private fun loadUserInfo() {
        lifecycleScope.launch {
            try {
                showUserInfo(authRepository.me())
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@EditUserInfoActivity,
                    e.message ?: getString(R.string.txt_changeFailed)
                )
            }
        }
    }

    private fun showUserInfo(profile: UserProfile) {
        itemNameList.clear()
        userInfoList.clear()
        // 姓名
        itemNameList.add("name")
        userInfoList.add(UserInfo(getString(R.string.txt_name), profile.name ?: ""))
        // 年龄
        itemNameList.add("age")
        userInfoList.add(UserInfo(getString(R.string.txt_age), profile.age?.toString() ?: ""))
        // 性别
        itemNameList.add("sex")
        userInfoList.add(UserInfo(getString(R.string.txt_sex), sexLabel(profile.sex)))
        // 手机号码
        itemNameList.add("phoneNumber")
        userInfoList.add(UserInfo(getString(R.string.txt_phoneNumber), profile.phone))
        mAdapter.notifyDataSetChanged()
    }

    /**
     * 把单个字段的修改提交到服务端，成功后用返回的资料刷新列表。
     */
    private fun updateUserInfo(itemName: String, newValue: String) {
        val age = if (itemName == "age") newValue.toIntOrNull() else null
        if (itemName == "age" && age == null) {
            ToastUtils.showShortCenter(this, getString(R.string.txt_changeFailed))
            return
        }
        val sex = if (itemName == "sex") sexValue(newValue) else null
        if (itemName == "sex" && sex == null) {
            ToastUtils.showShortCenter(this, getString(R.string.txt_changeFailed))
            return
        }
        lifecycleScope.launch {
            try {
                val profile = authRepository.updateProfile(
                    name = if (itemName == "name") newValue else null,
                    age = age,
                    sex = sex,
                )
                showUserInfo(profile)
                ToastUtils.showShortCenter(
                    this@EditUserInfoActivity,
                    getString(R.string.txt_changeSuccessfully)
                )
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@EditUserInfoActivity,
                    e.message ?: getString(R.string.txt_changeFailed)
                )
            }
        }
    }

    private fun sexLabel(sex: String?): String = when (sex) {
        "MALE" -> getString(R.string.txt_male)
        "FEMALE" -> getString(R.string.txt_female)
        else -> getString(R.string.txt_unknown)
    }

    private fun sexValue(text: String): String? = when (text.lowercase()) {
        "男", "male" -> "MALE"
        "女", "female" -> "FEMALE"
        else -> null
    }
    // endregion
}
