package com.qjh.eyehelp.fragment.main

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.adapter.FragmentStateAdapter

import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.fragment.tab.TabFragment
import com.qjh.eyehelp.view.TitleMessageView

/**
 * 预约问诊Fragment
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class AppointmentFragment : Fragment() {

    // ** BUG: 添加预约后没有刷新本页面

    private lateinit var mTitleView: TitleMessageView
    private lateinit var mTvAppointmentTypeCheck: TextView
    private lateinit var mTvAppointmentTypeTrain: TextView
    private lateinit var mTvNewAppointment: TextView
    private lateinit var mTabLayout: TabLayout
    private lateinit var mViewPager: ViewPager2

    private lateinit var preActivity: BaseActivity
    private lateinit var tabTitles: Array<String>
    private lateinit var tabFragments: ArrayList<TabFragment>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_appointment, container, false)

        // mTitleView
        mTitleView = view.findViewById(R.id.tmv_appointmentFragment)
        mTitleView.setTitle(getString(R.string.txt_appointment)) // 设置标题为“预约问诊”

        preActivity = requireActivity() as BaseActivity
        mTvAppointmentTypeCheck = view.findViewById(R.id.tv_appointmentType_check)
        mTvAppointmentTypeTrain = view.findViewById(R.id.tv_appointmentType_train)

        // mTvNewAppointment
        mTvNewAppointment = view.findViewById(R.id.tv_newAppointment)
        mTvNewAppointment.setOnClickListener {
            val intent = Intent(preActivity, AppointmentActivity::class.java)
            startActivity(intent) // 新建预约，打开预约界面
        }

        // region Tab
        mTabLayout = view.findViewById(R.id.tabLayout_appointment)
        mViewPager = view.findViewById(R.id.viewPager_appointment)

        // 设置标签标题
        tabTitles = arrayOf(
            getString(R.string.tab_title_all), // 全部
            getString(R.string.tab_title_processing), // 受理中
            getString(R.string.tab_title_confirmed), // 已确认
            getString(R.string.tab_title_cancelled) // 已取消
        )

        // 创建对应个数fragment
        tabFragments = ArrayList()
        for (i in tabTitles.indices) {
            mTabLayout.addTab(mTabLayout.newTab().setText(tabTitles[i]))
            tabFragments.add(TabFragment.newInstance(tabTitles[i]))
        }
        mViewPager.adapter = MyFragmentStateAdapter(preActivity)
        // 设置TabLayout和ViewPager联动
        TabLayoutMediator(mTabLayout, mViewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
        // endregion

        // mTvAppointmentTypeCheck
        mTvAppointmentTypeCheck.setOnClickListener {
            mTvAppointmentTypeCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24F)
            mTvAppointmentTypeCheck.setTextColor(preActivity.getColor(android.R.color.white))

            mTvAppointmentTypeTrain.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16F)
            mTvAppointmentTypeTrain.setTextColor(preActivity.getColor(R.color.colorBlue))

            if (tabFragments[0].getAppointmentType() == TabFragment.APPOINTMENT_TYPE_TRAIN) {
                for (i in tabFragments.indices) {
                    tabFragments[i].setAppointmentType(TabFragment.APPOINTMENT_TYPE_CHECK)
                    tabFragments[i].refreshAppointment(i)
                }
            }
        }

        // mTvAppointmentTypeTrain
        mTvAppointmentTypeTrain.setOnClickListener {
            mTvAppointmentTypeTrain.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24F)
            mTvAppointmentTypeTrain.setTextColor(preActivity.getColor(android.R.color.white))

            mTvAppointmentTypeCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16F)
            mTvAppointmentTypeCheck.setTextColor(preActivity.getColor(R.color.colorBlue))

            if (tabFragments[0].getAppointmentType() == TabFragment.APPOINTMENT_TYPE_CHECK) {
                for (i in tabFragments.indices) {
                    tabFragments[i].setAppointmentType(TabFragment.APPOINTMENT_TYPE_TRAIN)
                    tabFragments[i].refreshAppointment(i)
                }
            }
        }
        return view
    }

    override fun onResume() {
        super.onResume()
        val myApplication = requireActivity().applicationContext as MyApplication
        if (myApplication.getNewAppointment(requireActivity() as BaseActivity)) {
            for (i in tabFragments.indices) {
                tabFragments[i].refreshAppointment(i)
            }
            myApplication.setNewAppointment(requireActivity() as BaseActivity, false)
        }
    }

    private inner class MyFragmentStateAdapter(activity: BaseActivity) :
        FragmentStateAdapter(activity) {

        override fun createFragment(position: Int) = tabFragments[position]

        override fun getItemCount() = tabFragments.size
    }
}