package com.qjh.eyehelp.activities.main

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.addCallback
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.fragment.main.*
import com.qjh.eyehelp.utils.login.LoginUtils

/**
 * 主界面Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class BaseHomeActivity : BaseActivity(), View.OnClickListener {

    // region Attributes
    private lateinit var mTabHome: TextView          // 菜单项：首页
    private lateinit var mTabVisionRecords: TextView // 菜单项：视光档案
    private lateinit var mTabAppointment: TextView   // 菜单项：在线预约
    private lateinit var mTabPersonal: TextView      // 菜单项：个人中心

    private var mBaseFragment1: HomepageFragment? = null           // 子页面：首页
    private var mBaseFragment2: VisionRecordsFragment? = null      // 子页面：视光档案
    private var mBaseFragment3: AppointmentFragment? = null // 子页面：在线预约
    private var mBaseFragment4: PersonalFragment? = null           // 子页面：个人中心

    private lateinit var mFrameLayoutContent: FrameLayout // 子页面的容器
    private lateinit var mFragmentManager: FragmentManager
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_home)
        onBackPressedDispatcher.addCallback(this) {
            LoginUtils.onBackPressed(this@BaseHomeActivity) // 按两下Back键才退出
        }

        // 初始化菜单项, 必须先保证所有变量被初始化
        mTabHome = findViewById(R.id.tv_baseHome_home)
        mTabVisionRecords = findViewById(R.id.tv_baseHome_visionRecords)
        mTabAppointment = findViewById(R.id.tv_baseHome_appointment)
        mTabPersonal = findViewById(R.id.tv_baseHome_personal)

        // 菜单项单击事件绑定
        mTabHome.setOnClickListener(this)
        mTabVisionRecords.setOnClickListener(this)
        mTabAppointment.setOnClickListener(this)
        mTabPersonal.setOnClickListener(this)

        // 菜单管理
        mFrameLayoutContent = findViewById(R.id.fragmentContainer_baseHome)
        mFragmentManager = supportFragmentManager

        onClick(mTabHome) // 默认初始页面为‘首页（Homepage）’
    }

    /**
     * 重置所有菜单项的选中状态（取消所有选中）
     */
    private fun resetSelections() {
        mTabHome.isSelected = false
        mTabVisionRecords.isSelected = false
        mTabAppointment.isSelected = false
        mTabPersonal.isSelected = false
    }

    /**
     * 隐藏所有菜单子页面
     */
    private fun hideAllFragment(transaction: FragmentTransaction) {
        if (mBaseFragment1 != null) {
            transaction.hide(mBaseFragment1!!)
        }
        if (mBaseFragment2 != null) {
            transaction.hide(mBaseFragment2!!)
        }
        if (mBaseFragment3 != null) {
            transaction.hide(mBaseFragment3!!)
        }
        if (mBaseFragment4 != null) {
            transaction.hide(mBaseFragment4!!)
        }
    }

    /**
     * 菜单项单击事件
     */
    override fun onClick(v: View) {
        val transaction = mFragmentManager.beginTransaction()

        resetSelections() // 取消之前选中菜单项
        hideAllFragment(transaction) // 隐藏之前选中页面

        when (v.id) {
            // 菜单项：首页
            R.id.tv_baseHome_home -> {
                mTabHome.isSelected = true // 选中当前点击菜单项
                if (mBaseFragment1 == null) {
                    mBaseFragment1 = HomepageFragment()
                    transaction.add(R.id.fragmentContainer_baseHome, mBaseFragment1!!)
                } else {
                    transaction.show(mBaseFragment1!!)
                }
            }
            // 菜单项：视光档案
            R.id.tv_baseHome_visionRecords -> {
                mTabVisionRecords.isSelected = true
                if (mBaseFragment2 == null) {
                    mBaseFragment2 = VisionRecordsFragment()
                    transaction.add(R.id.fragmentContainer_baseHome, mBaseFragment2!!)
                } else {
                    transaction.show(mBaseFragment2!!)
                }
            }
            R.id.tv_baseHome_appointment -> {
                // 菜单项：在线预约
                mTabAppointment.isSelected = true
                if (mBaseFragment3 == null) {
                    mBaseFragment3 = AppointmentFragment()
                    transaction.add(R.id.fragmentContainer_baseHome, mBaseFragment3!!)
                } else {
                    transaction.show(mBaseFragment3!!)
                }
            }
            R.id.tv_baseHome_personal -> {
                // 菜单项：个人中心
                mTabPersonal.isSelected = true
                if (mBaseFragment4 == null) {
                    mBaseFragment4 = PersonalFragment()
                    transaction.add(R.id.fragmentContainer_baseHome, mBaseFragment4!!)
                } else {
                    transaction.show(mBaseFragment4!!)
                }
            }
        }
        transaction.commit() // 提交事务
    }

    // endregion
}