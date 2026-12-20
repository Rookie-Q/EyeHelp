package com.qjh.eyehelp.server.domain.feedback

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface FeedbackRepository : JpaRepository<Feedback, Long> {
    fun findByStatus(status: String, pageable: Pageable): Page<Feedback>
    fun countByStatus(status: String): Long
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Feedback>
}
