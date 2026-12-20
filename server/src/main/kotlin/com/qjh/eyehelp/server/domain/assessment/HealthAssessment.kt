package com.qjh.eyehelp.server.domain.assessment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "health_assessments")
class HealthAssessment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(nullable = false)
    var score: Int = 0,

    @Column(nullable = false, length = 10)
    var level: String = "",

    /** 回答“是”的问题序号，逗号分隔，便于审计。 */
    @Column(nullable = false, columnDefinition = "text")
    var answers: String = "",

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
