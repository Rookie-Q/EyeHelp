package com.qjh.eyehelp.fragment.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.personal.EditUserInfoActivity
import com.qjh.eyehelp.adapter.PersonalAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.personal.Personal
import com.qjh.eyehelp.view.TitleMessageView

/**
 * 个人中心Fragment
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class PersonalFragment : Fragment() {

    // region Attributes
    private lateinit var mTmv: TitleMessageView
    private lateinit var mTvUsername: TextView
    private lateinit var mTvUserPhoneNumber: TextView
    private lateinit var mTvEditUserInfo: TextView
    private lateinit var mRvPersonal: RecyclerView
    private val personalList = ArrayList<Personal>()
    // endregion

    // region Functions
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_personal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as BaseActivity
        // mTmv
        mTmv = activity.findViewById(R.id.tmv_personal)
        mTmv.setTitle(getString(R.string.txt_personal)) // 设置标题为“个人中心”

        // mTvUsername, mTvUserPhoneNumber
        mTvUsername = activity.findViewById(R.id.tv_username)
        mTvUserPhoneNumber = activity.findViewById(R.id.tv_userPhoneNumber)
        val myApplication = activity.applicationContext as MyApplication
        val loginUser = myApplication.getLoginUser()
        mTvUsername.text = loginUser.name
        mTvUserPhoneNumber.text = loginUser.phoneNumber.substring(0 until 3) + "****" + loginUser.phoneNumber.substring(7 until 11)
        myApplication.setLoginUserView(mTvUsername, mTvUserPhoneNumber)

        // mTvEditUserInfo
        mTvEditUserInfo = activity.findViewById(R.id.tv_editUserInfo)
        mTvEditUserInfo.setOnClickListener {
            val intent = Intent(activity, EditUserInfoActivity::class.java)
            activity.startActivity(intent) // 打开编辑个人信息界面
        }

        // mRvPersonal
        mRvPersonal = activity.findViewById(R.id.rv_personal)
        // 添加Android自带的分割线
        mRvPersonal.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        initPersonalItems() // 初始化个人中心子项
        val layoutManager = LinearLayoutManager(activity)
        mRvPersonal.layoutManager = layoutManager
        val adapter = PersonalAdapter(activity, personalList)
        mRvPersonal.adapter = adapter
    }

    private fun initPersonalItems() {
        personalList.add(
            Personal(getString(R.string.txt_personalInfo), R.drawable.bg_edit_user_info)
        )
        personalList.add(
            Personal(getString(R.string.txt_feedback), R.drawable.bg_feedback)
        )
        personalList.add(
            Personal(getString(R.string.txt_systemSetting), R.drawable.bg_system_setting)
        )
    }
    // endregion
}