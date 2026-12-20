package com.qjh.eyehelp.server.admin

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.auth.TokenService
import com.qjh.eyehelp.server.auth.UnauthorizedException
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.manager.Manager
import com.qjh.eyehelp.server.domain.manager.ManagerRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class AdminLoginRequest(
    @field:NotBlank val username: String = "",
    @field:NotBlank val password: String = "",
)

data class AdminProfile(
    val id: Long,
    val username: String,
    val displayName: String,
    val role: String,
)

data class AdminTokenResponse(
    val accessToken: String,
    val expiresIn: Long,
    val admin: AdminProfile,
)

@RestController
@RequestMapping("/api/v1/admin/auth")
class AdminAuthController(
    private val managerRepository: ManagerRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenService: TokenService,
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: AdminLoginRequest): ApiResponse<AdminTokenResponse> {
        val manager = managerRepository.findByUsername(request.username.trim())
            ?: throw UnauthorizedException("账号或密码错误")
        if (manager.status != "ACTIVE") {
            throw UnauthorizedException("账号已停用")
        }
        if (!passwordEncoder.matches(request.password, manager.passwordHash)) {
            throw UnauthorizedException("账号或密码错误")
        }

        val managerId = requireNotNull(manager.id)
        val token = tokenService.issueAccessToken(Actors.adminSubject(managerId), listOf(manager.role))
        return ApiResponse.ok(
            AdminTokenResponse(
                accessToken = token.accessToken,
                expiresIn = token.expiresIn,
                admin = manager.toProfile(),
            ),
        )
    }

    private fun Manager.toProfile(): AdminProfile =
        AdminProfile(
            id = requireNotNull(id),
            username = username,
            displayName = displayName,
            role = role,
        )
}
