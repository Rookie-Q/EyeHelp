package com.qjh.eyehelp.server.config

import com.qjh.eyehelp.server.domain.manager.Manager
import com.qjh.eyehelp.server.domain.manager.ManagerRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.security.SecureRandom
import java.util.Base64

/**
 * 首次启动时创建初始管理员：优先使用 EYEHELP_ADMIN_PASSWORD，
 * 未配置时生成随机密码并在启动日志中打印一次，避免明文默认密码入库。
 */
@Component
class AdminBootstrap(
    private val managerRepository: ManagerRepository,
    private val passwordEncoder: PasswordEncoder,
    private val properties: BootstrapAdminProperties,
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (managerRepository.count() > 0) {
            return
        }

        val generated = properties.adminPassword.isBlank()
        val password = if (generated) generatePassword() else properties.adminPassword
        managerRepository.save(
            Manager(
                username = properties.adminUsername,
                passwordHash = requireNotNull(passwordEncoder.encode(password)),
                displayName = properties.adminDisplayName,
                role = "ADMIN",
            ),
        )

        if (generated) {
            log.warn(
                "已创建初始管理员 {}，本次启动密码：{}。请通过 EYEHELP_ADMIN_PASSWORD 配置固定密码并尽快修改。",
                properties.adminUsername,
                password,
            )
        } else {
            log.info("已创建初始管理员 {}", properties.adminUsername)
        }
    }

    private fun generatePassword(): String {
        val bytes = ByteArray(12)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
}
