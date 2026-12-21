package com.qjh.eyehelp.ui.base

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.userMessage
import com.qjh.eyehelp.utils.AppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 页面 ViewModel 基座：统一加载态与错误提示，Activity/Fragment 只观察状态并渲染。
 */
abstract class BaseViewModel : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** 本地校验类错误，界面用字符串资源展示。 */
    private val _errorRes = MutableStateFlow<Int?>(null)
    val errorRes: StateFlow<Int?> = _errorRes.asStateFlow()

    /** 界面弹出提示后清除错误，避免旋转或重返页面时重复弹出。 */
    fun consumeError() {
        _error.value = null
        _errorRes.value = null
    }

    protected fun setErrorRes(@StringRes res: Int) {
        _errorRes.value = res
    }

    protected fun setError(message: String?) {
        _error.value = message
    }

    /**
     * 统一把 API 错误转成可展示文案：服务端给了具体消息就用它，
     * 否则取本地资源（借助 [AppStrings]，保证只监听 error 的页面也能看到提示）。
     */
    protected fun setError(e: ApiException) {
        val context = AppStrings.contextOrNull()
        _error.value = if (context != null) {
            e.userMessage(context)
        } else {
            e.message
        }
    }

    protected fun launchRequest(showLoading: Boolean = true, block: suspend () -> Unit) {
        viewModelScope.launch {
            if (showLoading) {
                _loading.value = true
            }
            try {
                block()
            } catch (e: ApiException) {
                setError(e)
            } finally {
                if (showLoading) {
                    _loading.value = false
                }
            }
        }
    }
}
