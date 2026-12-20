package com.qjh.eyehelp.server.domain.user

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {
    fun findByPhone(phone: String): User?

    fun findByPhoneContainingOrNameContaining(
        phone: String,
        name: String,
        pageable: Pageable,
    ): Page<User>
}
