package com.qjh.eyehelp.utils.login

import android.content.Context
import com.qjh.eyehelp.R
import com.qjh.eyehelp.utils.ToastUtils

/**
 * 格式检验工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object SyntaxCheckUtils {

    // "[1]"代表第1位为数字1，"[358]"代表第二位可以为3、5、8中的一个，"\\d{9}"代表后面是可以是0～9的数字，有9位
    private const val phoneNumberRegex = "[1][358]\\d{9}"

    /**
     * 验证手机号格式是否正确（中国大陆），若为其他国家的需作代码修改
     * @param phoneNumber   手机号
     * @return [Boolean]    是否为正确手机号（非空、长度为11、由1[358][0~9]组成）
     */
    fun isPhoneNumber(context: Context, phoneNumber: String): Boolean {
        val text = when {
            phoneNumber.isEmpty() -> context.getString(R.string.enterTips_phoneNumber_empty)
            phoneNumber.length != 11 -> context.getString(R.string.enterTips_phoneNumber_11)
            !phoneNumber.matches(phoneNumberRegex.toRegex()) -> context.getString(R.string.enterTips_phoneNumber_incorrect)
            else -> return true
        }
        ToastUtils.showShortCenter(context, text)
        return false
    }

    /**
     * 验证密码格式是否正确
     * @param password      密码
     * @return [Boolean]    是否为正确密码（非空、长度不小于6）
     */
    fun isPassword(context: Context, password: String): Boolean {
        val text = when {
            password.isEmpty() -> context.getString(R.string.enterTips_password_empty)
            password.length < 6 -> context.getString(R.string.enterTips_password_6)
            else -> return true
        }
        ToastUtils.showShortCenter(context, text)
        return false
    }
}