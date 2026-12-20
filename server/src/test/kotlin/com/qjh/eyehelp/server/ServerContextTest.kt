package com.qjh.eyehelp.server

import com.qjh.eyehelp.server.domain.manager.ManagerRepository
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

/**
 * 使用本地 PostgreSQL（eyehelp_test）验证 Flyway 迁移、JPA 映射与初始管理员种子。
 */
@SpringBootTest
@ActiveProfiles("test")
class ServerContextTest {

    @Autowired
    private lateinit var managerRepository: ManagerRepository

    @Test
    fun `context loads schema validates and admin seeded`() {
        assertTrue(managerRepository.count() > 0)
    }
}
