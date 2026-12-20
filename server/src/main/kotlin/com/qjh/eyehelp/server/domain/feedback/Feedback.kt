package com.qjh.eyehelp.server.domain.feedback

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "feedback")
class Feedback(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(nullable = false, length = 20)
    var type: String = "SUGGESTION",

    @Column(nullable = false, length = 1000)
    var content: String = "",

    @Column(nullable = false, length = 20)
    var status: String = "OPEN",

    @Column(columnDefinition = "text")
    var reply: String? = null,

    @Column(name = "handled_by")
    var handledBy: Long? = null,

    @Column(name = "handled_at")
    var handledAt: Instant? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
