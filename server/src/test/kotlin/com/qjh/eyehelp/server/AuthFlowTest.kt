package com.qjh.eyehelp.server

import com.jayway.jsonpath.JsonPath
import com.jayway.jsonpath.PathNotFoundException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.random.Random

/**
 * 短信登录 -> 注册 -> 访问 /me -> 刷新 -> 登出 的端到端流程。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthFlowTest {

    @Value("\${local.server.port}")
    private var port: Int = 0

    private val http: HttpClient = HttpClient.newHttpClient()

    @Test
    fun `sms login registration refresh and logout`() {
        val phone = "139" + Random.nextLong(10_000_000L, 100_000_000L)
        val sendBody = """{"phone":"$phone","purpose":"LOGIN"}"""

        val send = post("/api/v1/auth/sms/send", sendBody)
        assertEquals(200, send.statusCode())
        val code = read(send.body(), "$.data.debugCode")
        assertNotNull(code)

        val resend = post("/api/v1/auth/sms/send", sendBody)
        assertEquals(429, resend.statusCode())

        val verify = post(
            "/api/v1/auth/sms/verify",
            """{"phone":"$phone","code":"$code","purpose":"LOGIN"}""",
        )
        assertEquals(200, verify.statusCode())
        assertEquals("true", read(verify.body(), "$.data.registrationRequired"))
        val registrationToken = read(verify.body(), "$.data.registrationToken")
        assertNotNull(registrationToken)

        val register = post(
            "/api/v1/auth/register",
            """{"registrationToken":"$registrationToken","name":"测试用户","age":10,"sex":"MALE"}""",
        )
        assertEquals(200, register.statusCode())
        assertEquals(phone, read(register.body(), "$.data.user.phone"))
        val accessToken = requireNotNull(read(register.body(), "$.data.accessToken"))
        val refreshToken = requireNotNull(read(register.body(), "$.data.refreshToken"))

        val me = get("/api/v1/me", accessToken)
        assertEquals(200, me.statusCode())
        assertEquals(phone, read(me.body(), "$.data.phone"))

        val meWithRegistrationToken = get("/api/v1/me", registrationToken)
        assertEquals(401, meWithRegistrationToken.statusCode())

        // 已注册用户再次短信登录：走数据库读取用户的分支
        val reloginSend = post("/api/v1/auth/sms/send", """{"phone":"$phone","purpose":"REGISTER"}""")
        assertEquals(200, reloginSend.statusCode())
        val reloginCode = requireNotNull(read(reloginSend.body(), "$.data.debugCode"))
        val relogin = post(
            "/api/v1/auth/sms/verify",
            """{"phone":"$phone","code":"$reloginCode","purpose":"REGISTER"}""",
        )
        assertEquals(200, relogin.statusCode())
        assertEquals("false", read(relogin.body(), "$.data.registrationRequired"))
        assertNotNull(read(relogin.body(), "$.data.token.accessToken"))
        assertEquals(phone, read(relogin.body(), "$.data.token.user.phone"))

        val refreshed = post("/api/v1/auth/refresh", """{"refreshToken":"$refreshToken"}""")
        assertEquals(200, refreshed.statusCode())
        val rotatedRefreshToken = requireNotNull(read(refreshed.body(), "$.data.refreshToken"))

        val replayRefresh = post("/api/v1/auth/refresh", """{"refreshToken":"$refreshToken"}""")
        assertEquals(401, replayRefresh.statusCode())

        val logout = post("/api/v1/auth/logout", """{"refreshToken":"$rotatedRefreshToken"}""")
        assertEquals(200, logout.statusCode())
        assertTrue(read(logout.body(), "$.data.revoked") == "true")

        val refreshAfterLogout = post("/api/v1/auth/refresh", """{"refreshToken":"$rotatedRefreshToken"}""")
        assertEquals(401, refreshAfterLogout.statusCode())
    }

    private fun post(path: String, body: String, token: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI.create("http://localhost:$port$path"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun get(path: String, token: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI.create("http://localhost:$port$path")).GET()
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun read(json: String, path: String): String? =
        try {
            JsonPath.read<Any>(json, path).toString()
        } catch (_: PathNotFoundException) {
            null
        }
}
