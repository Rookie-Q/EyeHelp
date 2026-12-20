package com.qjh.eyehelp.fragment.tab

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.Appointment
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppointmentDto
import com.qjh.eyehelp.data.remote.AppointmentRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.AppointmentView
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


class TabFragment : Fragment() {

    private var appointments: ArrayList<Appointment>? = null
    private var appointmentType = APPOINTMENT_TYPE_CHECK // 默认打开“检查预约”
    private var mRootView: WeakReference<ScrollView>? = null
    private var isTypeChanged: Boolean = false
    private var tabState: String = TAB_STATE_ALL
    private var tabTitle: String = ""

    private val appointmentRepository = AppointmentRepository()
    private val timeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())

    companion object {
        const val APPOINTMENT_TYPE_CHECK = "检查预约"
        const val APPOINTMENT_TYPE_TRAIN = "训练预约"
        private const val TAB_TITLE = "tabTitle"
        private const val TAB_STATE_ALL = "all"
        private const val TAB_STATE_PROCESSING = "processing"
        private const val TAB_STATE_CONFIRMED = "confirmed"
        private const val TAB_STATE_CANCELLED = "cancelled"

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
        return mRootView?.get()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadAppointment() // 载入预约
    }

    /**
     * 从服务端拉取当前用户预约，再按当前标签页过滤展示。
     */
    private fun loadAppointment() {
        viewLifecycleOwner.lifecycleScope.launch {
            appointments = try {
                appointmentRepository.list().map { it.toLocal() }.toCollection(ArrayList())
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(requireContext(), e.message ?: "")
                arrayListOf()
            }
            renderAppointments()
        }
    }

    private fun renderAppointments() {
        val linearLayout = mRootView?.get()?.getChildAt(0) as? LinearLayout ?: return
        linearLayout.removeAllViews()
        val list = appointments ?: return
        val layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        layoutParams.gravity = Gravity.CENTER_HORIZONTAL
        for (appointment in list) {
            if (appointment.type == appointmentType &&
                (tabState == TAB_STATE_ALL || appointment.state == tabState)
            ) {
                val appointmentView = AppointmentView(requireActivity())
                appointmentView.setAppointment(appointment)
                appointmentView.layoutParams = layoutParams
                linearLayout.addView(appointmentView, -1)
            }
        }
    }

    private fun AppointmentDto.toLocal(): Appointment =
        Appointment(
            location = location,
            hospital = hospital,
            physician = physician,
            type = type,
            contactNumber = contactNumber,
            familyMember = familyMember,
            note = note.orEmpty(),
            time = formatTime(scheduledAt),
            state = when (status) {
                "PENDING" -> TAB_STATE_PROCESSING
                "CONFIRMED" -> TAB_STATE_CONFIRMED
                "CANCELLED" -> TAB_STATE_CANCELLED
                else -> "completed"
            },
            submitTime = formatTime(createdAt),
            remoteId = id,
        )

    private fun formatTime(raw: String): String =
        runCatching { timeFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)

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
