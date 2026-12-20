package com.qjh.eyehelp.server.auth

import com.qjh.eyehelp.server.config.SecurityProperties
import com.qjh.eyehelp.server.domain.auth.RefreshToken
import com.qjh.eyehelp.server.domain.auth.RefreshTokenRepository
import com.qjh.eyehelp.server.domain.user.Sex
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import com.qjh.eyehelp.server.user.UserProfile
import com.qjh.eyehelp.server.user.toProfile
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val user: UserProfile,
)

@Service
@Transactional
class AuthService(
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val tokenService: TokenService,
    private val properties: SecurityProperties,
    @Qualifier("registrationTokenDecoder") private val registrationTokenDecoder: JwtDecoder,
) {

    private val random = SecureRandom()

    fun issueRegistrationToken(phone: String): String =
        tokenService.issueRegistrationToken(phone).accessToken

    fun parseRegistrationToken(token: String): String {
        val jwt = try {
            registrationTokenDecoder.decode(token)
        } catch (_: JwtException) {
            throw UnauthorizedException("注册令牌无效或已过期")
        }
        if (jwt.getClaimAsString(TokenTypes.CLAIM) != TokenTypes.REGISTRATION) {
            throw UnauthorizedException("注册令牌无效或已过期")
        }
        return jwt.getClaimAsString("phone") ?: throw UnauthorizedException("注册令牌无效或已过期")
    }

    fun register(phone: String, name: String, age: Int, sex: Sex): TokenResponse {
        if (userRepository.findByPhone(phone) != null) {
            throw IllegalArgumentException("该手机号已注册")
        }
        val user = userRepository.save(
            User(
                phone = phone,
                name = name.trim(),
                age = age.toShort(),
                sex = sex,
            ),
        )
        return createSession(user)
    }

    fun createSession(user: User): TokenResponse {        val userId = requireNotNull(user.id)
        val access = tokenService.issueAccessToken(Actors.userSubject(userId), listOf("USER"))
        val refreshToken = createRefreshToken(userId)
        return TokenResponse(
            accessToken = access.accessToken,
            refreshToken = refreshToken,
            expiresIn = access.expiresIn,
            user = user.toProfile(),
        )
    }

    fun refresh(rawToken: String): TokenResponse {
        val stored = refreshTokenRepository.findByTokenHash(hash(rawToken))
            ?: throw UnauthorizedException("刷新令牌无效")
        if (stored.revokedAt != null || stored.expiresAt.isBefore(Instant.now())) {
            throw UnauthorizedException("刷新令牌已失效")
        }

        stored.revokedAt = Instant.now()
        refreshTokenRepository.save(stored)

        val user = userRepository.findById(stored.userId)
            .orElseThrow { UnauthorizedException("用户不存在") }
        if (user.status != "ACTIVE") {
            throw UnauthorizedException("账号已停用")
        }
        return createSession(user)
    }

    fun logout(rawToken: String) {
        val stored = refreshTokenRepository.findByTokenHash(hash(rawToken)) ?: return
        if (stored.revokedAt == null) {
            stored.revokedAt = Instant.now()
            refreshTokenRepository.save(stored)
        }
    }

    private fun createRefreshToken(userId: Long): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        val token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        refreshTokenRepository.save(
            RefreshToken(
                userId = userId,
                tokenHash = hash(token),
                expiresAt = Instant.now().plusSeconds(properties.refreshTokenTtlDays * 24 * 3600),
            ),
        )
        return token
    }

    private fun hash(token: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
