package com.qjh.eyehelp.view

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.EditText
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.utils.ToastUtils

/**
 * 自定义AlertDialog，用于UserInfoAdapter.kt
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object AlertDialogView {

    /**
     * 弹出单项编辑框，校验通过后通过 [onConfirm] 回传输入值。
     */
    fun showDialog(
        context: Context,
        title: String,
        itemName: String,
        name: String,
        value: String,
        onConfirm: (String) -> Unit
    ) {
        val builder = AlertDialog.Builder(context) // 创建对话框构建器
        // 获取布局
        val view = View.inflate(context, R.layout.view_alert_dialog, null)
        // 获取布局中的控件
        val tvTitle = view.findViewById(R.id.tv_alertDialog_title) as TextView
        val edtTxtInput = view.findViewById(R.id.edtTxt_alertDialog_input) as EditText
        tvTitle.text = name
        edtTxtInput.setText(value)
        builder.apply {
            setTitle(title).setIcon(android.R.drawable.ic_dialog_info)
            setView(view)
            setPositiveButton(context.getString(R.string.txt_ok)) { _, _ ->
                val result = edtTxtInput.text.toString().trim()
                if (result.isNotEmpty()) {
                    if (isValid(itemName, result)) {
                        onConfirm(result)
                    } else {
                        showFailedMessage(context)
                    }
                }
            }
            setNegativeButton(context.getString(R.string.txt_cancel), null)
            show()
        }
    }

    private fun isValid(itemName: String, result: String): Boolean = when (itemName) {
        // 年龄为1-120岁，与服务端校验保持一致
        "age" -> result.toIntOrNull()?.let { it in 1..120 } ?: false
        "sex" -> result in setOf("男", "male", "女", "female")
        else -> true
    }

    private fun showFailedMessage(context: Context) {
        ToastUtils.showShortCenter(context, context.getString(R.string.txt_changeFailed))
    }
}
