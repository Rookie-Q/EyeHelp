package com.qjh.eyehelp.server.domain.appointment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

enum class AppointmentStatus { PENDING, CONFIRMED, COMPLETED, CANCELLED }

@Entity
@Table(name = "appointments")
class Appointment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(nullable = false, length = 120)
    var location: String = "",

    @Column(nullable = false, length = 120)
    var hospital: String = "",

    @Column(nullable = false, length = 60)
    var physician: String = "",

    @Column(nullable = false, length = 40)
    var type: String = "",

    @Column(name = "contact_number", nullable = false, length = 30)
    var contactNumber: String = "",

    @Column(name = "family_member", nullable = false, length = 40)
    var familyMember: String = "",

    @Column(length = 500)
    var note: String? = null,

    @Column(name = "scheduled_at", nullable = false)
    var scheduledAt: Instant = Instant.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: AppointmentStatus = AppointmentStatus.PENDING,

    @Column(name = "idempotency_key", length = 64)
    var idempotencyKey: String? = null,

    @Column(name = "cancel_reason", length = 200)
    var cancelReason: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
