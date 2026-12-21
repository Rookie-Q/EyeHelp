package com.qjh.eyehelp.data.remote

import android.content.Context
import androidx.core.content.edit

/**
 * 访问令牌与刷新令牌的本地存储。
 */
class SessionStore(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun save(token: TokenResponse) {
        prefs.edit {
            putString(KEY_ACCESS_TOKEN, token.accessToken)
            putString(KEY_REFRESH_TOKEN, token.refreshToken)
            putLong(KEY_USER_ID, token.user.id)
            putString(KEY_PHONE, token.user.phone)
        }
    }

    fun accessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun refreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    /**
     * 本地是否保存了访问令牌，用于启动页判断登录态。
     */
    fun hasSession(): Boolean = !accessToken().isNullOrEmpty()

    fun userPhone(): String? = prefs.getString(KEY_PHONE, null)

    fun clear() {
        prefs.edit { clear() }
    }

    private companion object {
        const val FILE_NAME = "eyehelp_session"
        const val KEY_ACCESS_TOKEN = "accessToken"
        const val KEY_REFRESH_TOKEN = "refreshToken"
        const val KEY_USER_ID = "userId"
        const val KEY_PHONE = "phone"
    }
}
