package com.qjh.eyehelp.server.user

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.auth.UnauthorizedException
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.user.Sex
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class UserProfileUpdateRequest(
    @field:Size(max = 20) val name: String? = null,
    @field:Min(1) @field:Max(120) val age: Int? = null,
    val sex: Sex? = null,
)

@RestController
@RequestMapping("/api/v1")
@Transactional(readOnly = true)
class MeController(
    private val userRepository: UserRepository,
) {

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal jwt: Jwt): ApiResponse<UserProfile> =
        ApiResponse.ok(loadUser(jwt).toProfile())

    @PatchMapping("/me")
    @Transactional
    fun update(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UserProfileUpdateRequest,
    ): ApiResponse<UserProfile> {
        val user = loadUser(jwt)
        request.name?.let { user.name = it }
        request.age?.let { user.age = it.toShort() }
        request.sex?.let { user.sex = it }
        user.updatedAt = Instant.now()
        return ApiResponse.ok(userRepository.save(user).toProfile())
    }

    private fun loadUser(jwt: Jwt): User {
        val userId = Actors.requireUserId(jwt.subject)
        return userRepository.findById(userId).orElseThrow { UnauthorizedException("用户不存在") }
    }
}
