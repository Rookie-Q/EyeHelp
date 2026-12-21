package com.qjh.eyehelp.data.remote

import android.content.Context
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.qjh.eyehelp.BuildConfig
import com.qjh.eyehelp.R
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * 单例网络入口：注入访问令牌，遇到 401 时用刷新令牌换新并重试一次。
 */
object ApiClient {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    lateinit var sessionStore: SessionStore
        private set

    private var initialized = false

    fun init(context: Context) {
        if (initialized) {
            return
        }
        sessionStore = SessionStore(context)
        initialized = true
    }

    fun saveSession(token: TokenResponse) = sessionStore.save(token)

    fun clearSession() = sessionStore.clear()

    private val plainClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .build()
    }

    private val plainRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(plainClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val refreshApi: RefreshApi by lazy { plainRetrofit.create(RefreshApi::class.java) }

    val api: EyeHelpApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(
                plainClient.newBuilder()
                    .addInterceptor(authInterceptor)
                    .build(),
            )
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(EyeHelpApi::class.java)
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val accessToken = sessionStore.accessToken()
        val request = if (accessToken.isNullOrEmpty()) {
            original
        } else {
            original.newBuilder().header("Authorization", "Bearer $accessToken").build()
        }

        val response = chain.proceed(request)
        if (response.code != 401 || accessToken.isNullOrEmpty()) {
            return@Interceptor response
        }

        response.close()
        val renewed = synchronized(this) { renewAccessToken(accessToken) }
            ?: throw ApiException(null, R.string.msg_sessionExpired)
        chain.proceed(request.newBuilder().header("Authorization", "Bearer $renewed").build())
    }

    /**
     * 并发请求同时 401 时只刷新一次，其余请求直接复用新令牌。
     */
    private fun renewAccessToken(staleToken: String): String? {
        val current = sessionStore.accessToken()
        if (!current.isNullOrEmpty() && current != staleToken) {
            return current
        }
        val refreshToken = sessionStore.refreshToken() ?: return null
        return try {
            val response = refreshApi.refresh(RefreshBody(refreshToken)).execute()
            val body = response.body()
            val data = body?.data
            if (response.isSuccessful && body?.success == true && data != null) {
                sessionStore.save(data)
                data.accessToken
            } else {
                sessionStore.clear()
                null
            }
        } catch (_: Exception) {
            sessionStore.clear()
            null
        }
    }
}
