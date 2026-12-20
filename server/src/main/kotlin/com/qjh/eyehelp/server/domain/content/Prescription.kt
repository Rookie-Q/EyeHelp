package com.qjh.eyehelp.server.domain.content

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "prescriptions")
class Prescription(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 120)
    var name: String = "",

    @Column(name = "effect", nullable = false, length = 500)
    var effect: String = "",

    @Column(nullable = false, columnDefinition = "text")
    var component: String = "",

    @Column(name = "usage_text", nullable = false, length = 500)
    var usage: String = "",

    @Column(length = 120)
    var dosage: String? = null,

    @Column(name = "fit_people", length = 200)
    var fitPeople: String? = null,

    @Column(length = 500)
    var note: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
