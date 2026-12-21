package com.qjh.eyehelp.activities.main.personal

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
import com.qjh.eyehelp.ui.screen.personal.ProfileEditScreen
import com.qjh.eyehelp.ui.screen.personal.ProfileEditViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 编辑个人信息Activity：页面已迁移到 Compose（ProfileEditScreen），
 * 资料读取与逐字段修改都在 ProfileEditViewModel，这里只处理修改成功的提示与错误。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class EditUserInfoActivity : BaseActivity() {

    private val viewModel: ProfileEditViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                ProfileEditScreen(
                    state = state,
                    onBack = ::finish,
                    onUpdateName = viewModel::updateName,
                    onUpdateAge = viewModel::updateAge,
                    onUpdateSex = viewModel::updateSex,
                )
            }
        }
        observeViewModel()
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        if (state.saved) {
                            viewModel.consumeSaved()
                            ToastUtils.showShortCenter(
                                this@EditUserInfoActivity,
                                getString(R.string.txt_changeSuccessfully),
                            )
                        }
                    }
                }
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@EditUserInfoActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@EditUserInfoActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }
}
