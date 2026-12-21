package com.qjh.eyehelp.activities.main.appointment

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.appointment.AppointmentDetailsScreen
import com.qjh.eyehelp.ui.screen.appointment.AppointmentDetailsUi
import com.qjh.eyehelp.ui.screen.appointment.AppointmentDetailsViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 预约详情Activity：页面已迁移到 Compose（AppointmentDetailsScreen），
 * 详情内容仍由 Intent extra 传入，取消预约与状态刷新交给 AppointmentDetailsViewModel，
 * 本类只负责提示与返回。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class AppointmentDetailsActivity : BaseActivity() {

    private val viewModel: AppointmentDetailsViewModel by viewModels()

    private var remoteId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        remoteId = intent.getLongExtra("appointmentId", 0L)
        val details = AppointmentDetailsUi(
            submitTime = intent.getStringExtra("submitTime").orEmpty(),
            state = intent.getStringExtra("state").orEmpty(),
            location = intent.getStringExtra("location").orEmpty(),
            hospital = intent.getStringExtra("hospital").orEmpty(),
            physician = intent.getStringExtra("physician").orEmpty(),
            type = intent.getStringExtra("type").orEmpty(),
            contactNumber = intent.getStringExtra("contactNumber").orEmpty(),
            familyMember = intent.getStringExtra("familyMember").orEmpty(),
            date = intent.getStringExtra("date").orEmpty(),
            time = intent.getStringExtra("time").orEmpty(),
            note = intent.getStringExtra("note").orEmpty(),
        )
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                AppointmentDetailsScreen(
                    details = details,
                    state = state,
                    canCancel = remoteId > 0L,
                    onBack = ::finish,
                    onCancel = { viewModel.cancel(remoteId) },
                    onChange = {
                        ToastUtils.showShortCenter(this, getString(R.string.txt_underConstruction))
                    },
                    onHint = { errorRes ->
                        ToastUtils.showShortCenter(this, getString(errorRes))
                    },
                )
            }
        }
        observeViewModel()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        if (state.cancelled) {
                            viewModel.consumeCancelled()
                            ToastUtils.showShortCenter(
                                this@AppointmentDetailsActivity,
                                getString(R.string.txt_cancelSuccessfully),
                            )
                        }
                    }
                }
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@AppointmentDetailsActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
