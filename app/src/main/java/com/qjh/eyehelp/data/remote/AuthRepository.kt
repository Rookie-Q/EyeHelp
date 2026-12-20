package com.qjh.eyehelp.data.remote

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * 认证相关接口：验证码、注册、刷新、登出与当前用户。
 */
class AuthRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun sendSms(phone: String, purpose: String): SmsSendResult =
        apiCall { api.sendSms(SmsSendBody(phone = phone, purpose = purpose)) }

    suspend fun verifySms(phone: String, code: String, purpose: String): SmsVerifyResult =
        apiCall { api.verifySms(SmsVerifyBody(phone = phone, code = code, purpose = purpose)) }

    /**
     * 注册成功后服务端直接签发令牌，同时写入本地会话。
     */
    suspend fun register(
        registrationToken: String,
        name: String,
        age: Int,
        sex: String,
    ): TokenResponse {
        val token = apiCall {
            api.register(
                RegisterBody(
                    registrationToken = registrationToken,
                    name = name,
                    age = age,
                    sex = sex,
                ),
            )
        }
        ApiClient.saveSession(token)
        return token
    }

    suspend fun me(): UserProfile = apiCall { api.me() }

    /**
     * 更新当前用户资料，仅提交需要变更的字段。
     */
    suspend fun updateProfile(
        name: String? = null,
        age: Int? = null,
        sex: String? = null,
    ): UserProfile = apiCall {
        api.updateMe(UserProfileUpdateBody(name = name, age = age, sex = sex))
    }

    /**
     * 上传头像，服务端保存后返回带 avatarUrl 的最新资料。
     */
    suspend fun uploadAvatar(bytes: ByteArray, fileName: String, mimeType: String): UserProfile {
        val body = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", fileName, body)
        return apiCall { api.uploadAvatar(part) }
    }

    /**
     * 登出时先撤销服务端刷新令牌，再清理本地会话。
     */
    suspend fun logout() {
        val refreshToken = ApiClient.sessionStore.refreshToken()
        try {
            if (!refreshToken.isNullOrEmpty()) {
                apiCall { api.logout(RefreshBody(refreshToken)) }
            }
        } finally {
            ApiClient.clearSession()
        }
    }
}
