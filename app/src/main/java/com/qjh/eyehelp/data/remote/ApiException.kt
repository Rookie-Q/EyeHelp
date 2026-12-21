package com.qjh.eyehelp.data.remote

import android.content.Context
import androidx.annotation.StringRes
import com.qjh.eyehelp.R
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/**
 * 面向界面的统一 API 异常。
 *
 * 服务端返回的具体错误放在 [message]；本地兜底文案放在 [messageRes]，
 * 这样 ViewModel 层（无 Context）也能把错误转成字符串资源，由界面渲染出对应语言。
 */
class ApiException(
    override val message: String?,
    @StringRes val messageRes: Int = 0,
    val errorCode: Int? = null,
) : RuntimeException(message)

/** 界面展示用文案：优先服务端消息，其次本地资源。 */
fun ApiException.userMessage(context: Context): String {
    if (!message.isNullOrBlank()) {
        return message
    }
    val res = messageRes.takeIf { it != 0 } ?: R.string.msg_requestFailed
    return errorCode?.let { context.getString(res, it) } ?: context.getString(res)
}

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
            val serverMessage = envelope.error?.message?.takeIf { it.isNotBlank() }
            throw ApiException(serverMessage, R.string.msg_requestFailed)
        }
    } catch (e: ApiException) {
        throw e
    } catch (e: HttpException) {
        val serverMessage = e.serverMessage()
        if (serverMessage != null) {
            throw ApiException(serverMessage)
        }
        throw ApiException(null, R.string.msg_requestFailedWithCode, e.code())
    } catch (e: IOException) {
        throw ApiException(null, R.string.msg_networkFailed)
    }
}

private fun HttpException.serverMessage(): String? {
    val raw = runCatching { response()?.errorBody()?.string() }.getOrNull()
    return raw?.let {
        runCatching { errorJson.decodeFromString<ErrorEnvelope>(it).error?.message }.getOrNull()
    }?.takeIf { it.isNotBlank() }
}
