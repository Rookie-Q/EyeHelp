package com.qjh.eyehelp.server.auth

import com.qjh.eyehelp.server.config.SecurityProperties
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Service
import java.time.Instant

object TokenTypes {
    const val CLAIM = "typ"
    const val ACCESS = "access"
    const val REGISTRATION = "register"
}

data class IssuedToken(
    val accessToken: String,
    val expiresIn: Long,
)

@Service
class TokenService(
    private val jwtEncoder: JwtEncoder,
    private val properties: SecurityProperties,
) {

    fun issueAccessToken(subject: String, roles: List<String>): IssuedToken =
        issue(
            subject = subject,
            ttlMinutes = properties.accessTokenTtlMinutes,
            extraClaims = mapOf("roles" to roles),
            type = TokenTypes.ACCESS,
        )

    fun issueRegistrationToken(phone: String): IssuedToken =
        issue(
            subject = Actors.registrationSubject(phone),
            ttlMinutes = properties.registrationTokenTtlMinutes,
            extraClaims = mapOf("phone" to phone),
            type = TokenTypes.REGISTRATION,
        )

    private fun issue(
        subject: String,
        ttlMinutes: Long,
        extraClaims: Map<String, Any>,
        type: String,
    ): IssuedToken {
        val issuedAt = Instant.now()
        val ttlSeconds = ttlMinutes * 60
        val claims = JwtClaimsSet.builder()
            .issuer(properties.issuer)
            .subject(subject)
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plusSeconds(ttlSeconds))
            .claim(TokenTypes.CLAIM, type)
            .claims { it.putAll(extraClaims) }
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        val token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
        return IssuedToken(accessToken = token, expiresIn = ttlSeconds)
    }
}

object Actors {
    private const val USER_PREFIX = "user:"
    private const val ADMIN_PREFIX = "admin:"
    private const val REGISTRATION_PREFIX = "register:"

    fun userSubject(userId: Long): String = USER_PREFIX + userId

    fun adminSubject(managerId: Long): String = ADMIN_PREFIX + managerId

    fun registrationSubject(phone: String): String = REGISTRATION_PREFIX + phone

    fun requireUserId(subject: String?): Long =
        subject?.removePrefixIfStartsWith(USER_PREFIX)?.toLongOrNull()
            ?: throw UnauthorizedException("令牌主体无效")

    fun requireAdminId(subject: String?): Long =
        subject?.removePrefixIfStartsWith(ADMIN_PREFIX)?.toLongOrNull()
            ?: throw UnauthorizedException("令牌主体无效")

    private fun String.removePrefixIfStartsWith(prefix: String): String? =
        if (startsWith(prefix)) removePrefix(prefix) else null
}
