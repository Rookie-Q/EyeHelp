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
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.data.remote.SessionStore
import com.qjh.eyehelp.ui.screen.appointment.AppointmentCreateScreen
import com.qjh.eyehelp.ui.screen.appointment.AppointmentCreateViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 新建预约Activity：页面已迁移到 Compose（AppointmentCreateScreen），
 * 选择项校验与提交请求由页面与 AppointmentCreateViewModel 处理，
 * 本类只负责标题所需的入口类型、登录手机号、提示与关闭页面。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class AppointmentActivity : BaseActivity() {

    private val viewModel: AppointmentCreateViewModel by viewModels()

    /** 提交时间在进入页面时确定一次，避免重组时不断变化 */
    private val submitTime = DateTimeUtils.getFormattedDateTime()

    private var isDataCollection = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isDataCollection =
            intent.getStringExtra(MyApplication.APPOINTMENT_TYPE) == MyApplication.APPOINTMENT_DATA_COLLECTION
        val phone = SessionStore(this).userPhone().orEmpty()
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                AppointmentCreateScreen(
                    isDataCollection = isDataCollection,
                    submitTime = submitTime,
                    phone = phone,
                    state = state,
                    onBack = ::finish,
                    onSubmit = viewModel::submit,
                    onSubmittedConfirm = {
                        viewModel.consumeSubmitted()
                        finish()
                    },
                    onSelectIncomplete = { title ->
                        // 与旧版一致：底部提示还差哪一项没选
                        ToastUtils.showShortBottom(
                            this,
                            getString(R.string.txt_selectPlease) + " " + title,
                        )
                    },
                    onHint = { errorRes ->
                        ToastUtils.showShortBottom(this, getString(errorRes))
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
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@AppointmentActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(this@AppointmentActivity, getString(errorRes))
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
