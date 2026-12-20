package com.qjh.eyehelp.server.auth

import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.user.Sex
import com.qjh.eyehelp.server.domain.user.UserRepository
import com.qjh.eyehelp.server.sms.SmsCodeService
import com.qjh.eyehelp.server.sms.SmsPurpose
import com.qjh.eyehelp.server.sms.SmsSendResult
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class SmsSendRequest(
    @field:Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    val phone: String = "",
    val purpose: SmsPurpose = SmsPurpose.LOGIN,
)

data class SmsVerifyRequest(
    @field:Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    val phone: String = "",
    @field:Size(min = 4, max = 8, message = "验证码长度为 4-8 位")
    val code: String = "",
    val purpose: SmsPurpose = SmsPurpose.LOGIN,
)

data class SmsVerifyResult(
    val registrationRequired: Boolean,
    val registrationToken: String? = null,
    val token: TokenResponse? = null,
)

data class RegisterRequest(
    @field:NotBlank val registrationToken: String = "",
    @field:NotBlank @field:Size(max = 20, message = "姓名最多 20 个字符")
    val name: String = "",
    @field:Min(1) @field:Max(120) val age: Int = 0,
    val sex: Sex = Sex.UNKNOWN,
)

data class RefreshRequest(
    @field:NotBlank val refreshToken: String = "",
)

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val userRepository: UserRepository,
    private val smsCodeService: SmsCodeService,
    private val authService: AuthService,
) {

    @PostMapping("/sms/send")
    fun sendSms(@Valid @RequestBody request: SmsSendRequest): ApiResponse<SmsSendResult> =
        ApiResponse.ok(smsCodeService.send(request.phone, request.purpose))

    @PostMapping("/sms/verify")
    fun verifySms(@Valid @RequestBody request: SmsVerifyRequest): ApiResponse<SmsVerifyResult> {
        smsCodeService.verify(request.phone, request.purpose, request.code)

        val user = userRepository.findByPhone(request.phone)
            ?: return ApiResponse.ok(
                SmsVerifyResult(
                    registrationRequired = true,
                    registrationToken = authService.issueRegistrationToken(request.phone),
                ),
            )
        if (user.status != "ACTIVE") {
            throw UnauthorizedException("账号已停用")
        }
        return ApiResponse.ok(
            SmsVerifyResult(
                registrationRequired = false,
                token = authService.createSession(user),
            ),
        )
    }

    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ApiResponse<TokenResponse> {
        val phone = authService.parseRegistrationToken(request.registrationToken)
        return ApiResponse.ok(authService.register(phone, request.name, request.age, request.sex))
    }

    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshRequest): ApiResponse<TokenResponse> =
        ApiResponse.ok(authService.refresh(request.refreshToken))

    @PostMapping("/logout")
    fun logout(@Valid @RequestBody request: RefreshRequest): ApiResponse<Map<String, Boolean>> {
        authService.logout(request.refreshToken)
        return ApiResponse.ok(mapOf("revoked" to true))
    }
}
