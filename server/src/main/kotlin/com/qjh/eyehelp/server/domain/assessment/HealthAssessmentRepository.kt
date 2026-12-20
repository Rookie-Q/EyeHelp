package com.qjh.eyehelp.server.domain.assessment

import org.springframework.data.jpa.repository.JpaRepository

interface HealthAssessmentRepository : JpaRepository<HealthAssessment, Long> {
    fun findFirstByUserIdOrderByCreatedAtDesc(userId: Long): HealthAssessment?
}
