package com.qjh.eyehelp.utils

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.widget.Toast

/**
 * Toast工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
@SuppressLint("ShowToast")
object ToastUtils {

    private var toast: Toast? = null

    // region Functions
    /**
     * 弹出屏幕底部短时提示
     * @param context   上下文
     * @param text      提示信息
     */
    fun showShortBottom(context: Context, text: String) {
        if (toast == null) {
            toast = Toast.makeText(context, text, Toast.LENGTH_SHORT)
        }
        toast!!.apply {
            setText(text)
            show()
        }
    }

    /**
     * 弹出屏幕中间短时提示
     */
    fun showShortCenter(context: Context, text: String) {
        if (toast == null) {
            toast = Toast.makeText(context, text, Toast.LENGTH_SHORT)
        }
        toast!!.apply {
            setText(text)
            setGravity(Gravity.CENTER, 0, 0)
            show()
        }
    }

    /**
     * 弹出屏幕底部长时提示
     */
    fun showLongBottom(context: Context, text: String) {
        if (toast == null) {
            toast = Toast.makeText(context, text, Toast.LENGTH_LONG)
        }
        toast!!.apply {
            setText(text)
            show()
        }
    }
    // endregion
}