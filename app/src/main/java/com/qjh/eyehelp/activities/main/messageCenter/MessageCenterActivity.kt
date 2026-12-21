package com.qjh.eyehelp.activities.main.messageCenter

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.ui.screen.message.MessageCenterScreen
import com.qjh.eyehelp.ui.screen.message.MessageCenterViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

/**
 * 消息中心Activity：页面已迁移到 Compose（MessageCenterScreen），
 * 数据与已读同步在 MessageCenterViewModel，这里只处理返回与错误提示。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MessageCenterActivity : BaseActivity() {

    private val viewModel: MessageCenterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EyeHelpTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                MessageCenterScreen(
                    messages = state.messages,
                    loaded = state.loaded,
                    onBack = ::finish,
                    onMarkRead = viewModel::markRead,
                )
            }
        }
        observeViewModel()
        viewModel.refresh()
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.error.collect { error ->
                    if (error != null) {
                        ToastUtils.showShortCenter(this@MessageCenterActivity, error)
                        viewModel.consumeError()
                    }
                }
            }
        }
    }
}
