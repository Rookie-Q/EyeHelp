package com.qjh.eyehelp.server.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.nio.charset.StandardCharsets
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

@ConfigurationProperties(prefix = "eyehelp.security")
data class SecurityProperties(
    val jwtSecret: String = "",
    val issuer: String = "eyehelp-server",
    val accessTokenTtlMinutes: Long = 30,
    val registrationTokenTtlMinutes: Long = 10,
    val refreshTokenTtlDays: Long = 30,
) {
    fun secretKey(): SecretKey {
        val bytes = jwtSecret.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size >= 32) { "eyehelp.security.jwt-secret 至少需要 32 字节" }
        return SecretKeySpec(bytes, "HmacSHA256")
    }
}

@ConfigurationProperties(prefix = "eyehelp.bootstrap")
data class BootstrapAdminProperties(
    val adminUsername: String = "admin",
    val adminPassword: String = "",
    val adminDisplayName: String = "系统管理员",
)
