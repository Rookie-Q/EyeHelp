package com.qjh.eyehelp.utils

import android.content.Context
import androidx.annotation.StringRes

/**
 * 给没有 Context 的 ViewModel 提供字符串资源访问能力。
 * 只持有 applicationContext，避免内存泄漏，由 [com.qjh.eyehelp.application.MyApplication] 初始化。
 *
 * @author  qjh
 * @date    2026-12-21
 */
object AppStrings {

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** 应用未初始化时返回 null，调用方自行回退 */
    fun contextOrNull(): Context? = appContext

    fun get(@StringRes res: Int, vararg args: Any): String =
        appContext?.getString(res, *args).orEmpty()
}
