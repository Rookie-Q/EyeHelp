package com.qjh.eyehelp.view

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.EditText
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.SyntaxCheckUtils

/**
 * 自定义AlertDialog，用于UserInfoAdapter.kt
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object AlertDialogView {

    fun showDialog(
        context: Context,
        title: String,
        itemName: String,
        name: String,
        value: String
    ) {
        val builder = AlertDialog.Builder(context) // 创建对话框构建器
        // 获取布局
        val view = View.inflate(context, R.layout.view_alert_dialog, null)
        // 获取布局中的控件
        val tvTitle = view.findViewById(R.id.tv_alertDialog_title) as TextView
        val edtTxtInput = view.findViewById(R.id.edtTxt_alertDialog_input) as EditText
        tvTitle.text = name
        edtTxtInput.setText(value)
        val myApplication = context.applicationContext as MyApplication
        builder.apply {
            setTitle(title).setIcon(android.R.drawable.ic_dialog_info)
            setView(view)
            setPositiveButton(context.getString(R.string.txt_ok)) { _, _ ->
                val result = edtTxtInput.text.toString().trim()
                var isValid = true
                if (result.isNotEmpty()) {
                    if (itemName == "age") {
                        // 年龄为1-120岁
                        val age = result.toIntOrNull()
                        if (age == null || age < 1 || age > 120) {
                            isValid = false
                        }
                    } else if (itemName == "sex" && result !in setOf("男", "male", "女", "female")) {
                        isValid = false
                    } else if (itemName == "phoneNumber") {
                        val dbHelper =
                            MySQLiteOpenHelper(
                                context,
                                context.getString(R.string.app_database_name),
                                context.resources.getInteger(R.integer.app_database_version)
                            )
                        val db = dbHelper.writableDatabase
                        // 在确保result即phoneNumber不等于当前已登录用户的phoneNumber的情况下，
                        // 检查修改后的phoneNumber是否已存在（即不能修改为另一用户的phoneNumber）
                        if (!SyntaxCheckUtils.isPhoneNumber(context, result)
                            || dbHelper.isUserExists(db, result)
                        ) {
                            isValid = false
                        }
                    }
                    if (isValid) {
                        myApplication.updateUserInfoItem(result)
                    } else {
                        showFailedMessage(context)
                    }
                }
            }
            setNegativeButton(context.getString(R.string.txt_cancel), null)
            show()
        }
    }

    private fun showFailedMessage(context: Context) {
        ToastUtils.showShortCenter(context, context.getString(R.string.txt_changeFailed))
    }
}