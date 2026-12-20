package com.qjh.eyehelp.server.domain.manager

import org.springframework.data.jpa.repository.JpaRepository

interface ManagerRepository : JpaRepository<Manager, Long> {
    fun findByUsername(username: String): Manager?
}
