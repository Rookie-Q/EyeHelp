package com.qjh.eyehelp.server.user

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.auth.UnauthorizedException
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.time.Instant

/**
 * 当前用户头像上传，文件落盘后把相对地址写回 users.avatar_url。
 */
@RestController
@RequestMapping("/api/v1")
@Transactional(readOnly = true)
class AvatarController(
    private val userRepository: UserRepository,
    private val avatarStorage: AvatarStorage,
) {

    @PostMapping("/me/avatar")
    @Transactional
    fun upload(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam("file") file: MultipartFile,
    ): ApiResponse<UserProfile> {
        val user = loadUser(jwt)
        user.avatarUrl = avatarStorage.store(requireNotNull(user.id), file)
        user.updatedAt = Instant.now()
        return ApiResponse.ok(userRepository.save(user).toProfile())
    }

    private fun loadUser(jwt: Jwt): User {
        val userId = Actors.requireUserId(jwt.subject)
        return userRepository.findById(userId).orElseThrow { UnauthorizedException("用户不存在") }
    }
}
