package com.qjh.eyehelp.fragment.tab

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import com.qjh.eyehelp.R
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.Appointment
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.view.AppointmentView
import java.lang.ref.WeakReference


class TabFragment : Fragment() {

    private var appointments: ArrayList<Appointment>? = null
    private var appointmentType = APPOINTMENT_TYPE_CHECK // 默认打开“检查预约”
    private var mRootView: WeakReference<ScrollView>? = null
    private var isTypeChanged: Boolean = false

    companion object {
        const val APPOINTMENT_TYPE_CHECK = "检查预约"
        const val APPOINTMENT_TYPE_TRAIN = "训练预约"
        private const val TAB_TITLE = "tabTitle"
        private const val TAB_STATE_ALL = "all"
        private const val TAB_STATE_PROCESSING = "processing"
        private const val TAB_STATE_CONFIRMED = "confirmed"
        private const val TAB_STATE_CANCELLED = "cancelled"
        private lateinit var tabState: String
        private lateinit var tabTitle: String

        fun newInstance(title: String): TabFragment {
            val args = Bundle()
            args.putString(TAB_TITLE, title)
            val fragment = TabFragment()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        if (mRootView == null || mRootView?.get() == null) {
            tabTitle = arguments?.getString(TAB_TITLE)!!
            val view = inflater.inflate(
                when (tabTitle) {
                    getString(R.string.tab_title_processing) -> {
                        tabState = TAB_STATE_PROCESSING
                        R.layout.tab_fragment_processing
                    }
                    getString(R.string.tab_title_confirmed) -> {
                        tabState = TAB_STATE_CONFIRMED
                        R.layout.tab_fragment_confirmed
                    }
                    getString(R.string.tab_title_cancelled) -> {
                        tabState = TAB_STATE_CANCELLED
                        R.layout.tab_fragment_cancelled
                    }
                    else -> {
                        tabState = TAB_STATE_ALL
                        R.layout.tab_fragment_all
                    }
                }, container, false
            ) as ScrollView
            mRootView = WeakReference(view)
        } else {
            val parent = mRootView?.get()?.parent
            if (parent != null) {
                (parent as ViewGroup).removeView(mRootView?.get())
            }
        }
        loadAppointment() // 载入预约
        return mRootView?.get()
    }

    private fun loadAppointment() {
        // 获取当前用户的所有预约信息
        val dbHelper = MySQLiteOpenHelper(
            requireContext(),
            getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        val db = dbHelper.writableDatabase
        val myApplication = requireActivity().applicationContext as MyApplication
        appointments = dbHelper.getAppointment(db, myApplication.getLoginUser().phoneNumber)

        // 添加预约控件
        if (appointments != null) {
            val layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            layoutParams.gravity = Gravity.CENTER_HORIZONTAL
            for (appointment in appointments!!) {
                if (appointment.type == appointmentType && (tabState == TAB_STATE_ALL || appointment.state == tabState)) {
                    val appointmentView = AppointmentView(requireActivity())
                    appointmentView.setAppointment(appointment)
                    appointmentView.layoutParams = layoutParams
                    val linearLayout = mRootView?.get()?.getChildAt(0) as LinearLayout?
                    linearLayout!!.addView(appointmentView, -1)
                }
            }
        }
    }

    fun setAppointmentType(type: String) {
        if (type != APPOINTMENT_TYPE_CHECK && type != APPOINTMENT_TYPE_TRAIN)
            return
        isTypeChanged = if (appointmentType != type) {
            appointmentType = type
            true
        } else false
    }

    fun getAppointmentType() = appointmentType

    private fun refresh() {
        val linearLayout = mRootView?.get()?.getChildAt(0) as LinearLayout?
        if (linearLayout != null) {
            linearLayout.removeAllViews()
            tabState = when (mTabIndex) {
                1 -> TAB_STATE_PROCESSING
                2 -> TAB_STATE_CONFIRMED
                3 -> TAB_STATE_CANCELLED
                else -> TAB_STATE_ALL
            }
            loadAppointment()
        }
    }

    private var isRefresh = false
    private var mTabIndex = 0
    fun refreshAppointment(tabIndex: Int) {
        isRefresh = true
        mTabIndex = tabIndex
        if (this.isResumed) {
            refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        if (isRefresh) {
            refresh()
            isRefresh = false
        }
    }
}