package com.qjh.eyehelp.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/**
 * 面向界面的统一 API 异常，message 可直接提示用户。
 */
class ApiException(message: String) : RuntimeException(message)

@Serializable
private data class ErrorEnvelope(
    val success: Boolean = false,
    val error: ApiError? = null,
)

private val errorJson = Json { ignoreUnknownKeys = true }

/**
 * 调用接口并解包 ApiEnvelope：业务失败、HTTP 错误与网络异常统一转为 ApiException。
 */
internal suspend fun <T> apiCall(block: suspend () -> ApiEnvelope<T>): T {
    return try {
        val envelope = block()
        val data = envelope.data
        if (envelope.success && data != null) {
            data
        } else {
            throw ApiException(envelope.error?.message ?: "请求失败，请稍后重试")
        }
    } catch (e: ApiException) {
        throw e
    } catch (e: HttpException) {
        throw ApiException(e.serverMessage())
    } catch (e: IOException) {
        throw ApiException("网络连接失败，请检查网络后重试")
    }
}

private fun HttpException.serverMessage(): String {
    val raw = runCatching { response()?.errorBody()?.string() }.getOrNull()
    val parsed = raw?.let {
        runCatching { errorJson.decodeFromString<ErrorEnvelope>(it).error?.message }.getOrNull()
    }
    return parsed?.takeIf { it.isNotBlank() } ?: "请求失败（${code()}）"
}
