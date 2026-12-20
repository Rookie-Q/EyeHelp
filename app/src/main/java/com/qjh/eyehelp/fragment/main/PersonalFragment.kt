package com.qjh.eyehelp.fragment.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.qjh.eyehelp.BuildConfig
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.personal.EditUserInfoActivity
import com.qjh.eyehelp.adapter.PersonalAdapter
import com.qjh.eyehelp.bean.personal.Personal
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleMessageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 个人中心Fragment
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class PersonalFragment : Fragment() {

    // region Attributes
    private lateinit var mTmv: TitleMessageView
    private lateinit var mIvAvatar: ImageView
    private lateinit var mTvUsername: TextView
    private lateinit var mTvUserPhoneNumber: TextView
    private lateinit var mTvEditUserInfo: TextView
    private lateinit var mRvPersonal: RecyclerView
    private val personalList = ArrayList<Personal>()
    private val authRepository = AuthRepository()

    // 系统图片选择器，选中后直接上传
    private val pickAvatar =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                uploadAvatar(uri)
            }
        }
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

        // mIvAvatar：点击选择并上传新头像
        mIvAvatar = activity.findViewById(R.id.iv_avatar)
        mIvAvatar.setOnClickListener { pickAvatar.launch("image/*") }

        // mTvUsername, mTvUserPhoneNumber
        mTvUsername = activity.findViewById(R.id.tv_username)
        mTvUserPhoneNumber = activity.findViewById(R.id.tv_userPhoneNumber)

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

    override fun onResume() {
        super.onResume()
        // 从编辑页返回时同步最新资料
        if (this::mTvUsername.isInitialized) {
            refreshProfile()
        }
    }

    /**
     * 从服务端读取当前用户资料，姓名与手机号直接展示。
     */
    private fun refreshProfile() {
        val activity = requireActivity() as BaseActivity
        activity.lifecycleScope.launch {
            try {
                val profile = authRepository.me()
                mTvUsername.text = profile.name ?: ""
                mTvUserPhoneNumber.text = maskPhone(profile.phone)
                loadAvatar(profile.avatarUrl)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    activity,
                    e.message ?: getString(R.string.txt_changeFailed)
                )
            }
        }
    }

    /**
     * 读取所选图片并上传，成功后立即刷新头像。
     */
    private fun uploadAvatar(uri: Uri) {
        val activity = requireActivity() as BaseActivity
        activity.lifecycleScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    activity.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } ?: throw ApiException("无法读取所选图片")
                val mimeType = activity.contentResolver.getType(uri) ?: "image/jpeg"
                val profile = authRepository.uploadAvatar(bytes, "avatar", mimeType)
                loadAvatar(profile.avatarUrl)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    activity,
                    e.message ?: getString(R.string.txt_changeFailed)
                )
            }
        }
    }

    /**
     * 头像地址是服务端相对路径，拼接 API 地址后用 Glide 加载。
     */
    private fun loadAvatar(avatarUrl: String?) {
        val source: Any = if (avatarUrl.isNullOrEmpty()) {
            R.drawable.bg_avatar
        } else {
            BuildConfig.API_BASE_URL + avatarUrl.removePrefix("/")
        }
        Glide.with(requireActivity())
            .load(source)
            .centerCrop()
            .placeholder(R.drawable.bg_avatar)
            .into(mIvAvatar)
    }

    private fun maskPhone(phone: String): String =
        if (phone.length >= 11) {
            phone.substring(0 until 3) + "****" + phone.substring(7 until 11)
        } else {
            phone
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
