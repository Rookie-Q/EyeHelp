package com.qjh.eyehelp.server.sms

import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

data class SmsSendResult(
    val expiresInSeconds: Long,
    val debugCode: String? = null,
)

private data class SmsCodeEntry(
    val code: String,
    val sentAt: Instant,
    val expiresAt: Instant,
    var failedAttempts: Int = 0,
)

/**
 * 单实例内存验证码存储。多实例部署时替换为 Redis 实现，接口保持不变。
 */
@Service
class SmsCodeService(
    private val smsSender: SmsSender,
    private val properties: SmsProperties,
) {

    private val entries = ConcurrentHashMap<String, SmsCodeEntry>()
    private val random = SecureRandom()

    fun send(phone: String, purpose: SmsPurpose): SmsSendResult {
        val now = Instant.now()
        val key = key(phone, purpose)
        val existing = entries[key]
        if (existing != null && now.isBefore(existing.sentAt.plusSeconds(properties.resendIntervalSeconds))) {
            throw TooManyRequestsException("验证码发送过于频繁，请稍后再试")
        }

        val code = generateCode()
        entries[key] = SmsCodeEntry(
            code = code,
            sentAt = now,
            expiresAt = now.plusSeconds(properties.codeTtlSeconds),
        )
        smsSender.send(phone, code, purpose.name)
        return SmsSendResult(
            expiresInSeconds = properties.codeTtlSeconds,
            debugCode = code.takeIf { properties.exposeCode },
        )
    }

    fun verify(phone: String, purpose: SmsPurpose, code: String) {
        val key = key(phone, purpose)
        val entry = entries[key] ?: throw IllegalArgumentException("验证码错误或已过期")
        if (Instant.now().isAfter(entry.expiresAt)) {
            entries.remove(key)
            throw IllegalArgumentException("验证码错误或已过期")
        }
        if (!MessageDigest.isEqual(entry.code.toByteArray(), code.toByteArray())) {
            entry.failedAttempts += 1
            if (entry.failedAttempts >= properties.maxAttempts) {
                entries.remove(key)
            }
            throw IllegalArgumentException("验证码错误或已过期")
        }
        entries.remove(key)
    }

    private fun generateCode(): String = (random.nextInt(1_000_000)).toString().padStart(6, '0')

    private fun key(phone: String, purpose: SmsPurpose): String = "$purpose:$phone"
}
