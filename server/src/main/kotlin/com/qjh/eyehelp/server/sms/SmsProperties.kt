package com.qjh.eyehelp.server.sms

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "eyehelp.sms")
data class SmsProperties(
    val codeTtlSeconds: Long = 300,
    val resendIntervalSeconds: Long = 60,
    val maxAttempts: Int = 5,
    val exposeCode: Boolean = false,
)
