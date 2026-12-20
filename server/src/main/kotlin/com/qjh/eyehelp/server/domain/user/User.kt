package com.qjh.eyehelp.server.domain.user

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import java.time.Instant

enum class Sex { MALE, FEMALE, UNKNOWN }

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true, length = 20)
    var phone: String = "",

    @Column(length = 40)
    var name: String? = null,

    var age: Short? = null,

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    var sex: Sex? = null,

    @Column(nullable = false, length = 20)
    var status: String = "ACTIVE",

    @Column(name = "avatar_url", length = 255)
    var avatarUrl: String? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_units", joinColumns = [JoinColumn(name = "user_id")])
    @Column(name = "unit_id", nullable = false)
    var unitIds: MutableSet<Long> = mutableSetOf(),

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
