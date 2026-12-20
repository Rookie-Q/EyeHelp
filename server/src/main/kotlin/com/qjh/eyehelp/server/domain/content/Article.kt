package com.qjh.eyehelp.server.domain.content

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "articles")
class Article(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 160)
    var title: String = "",

    @Column(nullable = false, length = 500)
    var summary: String = "",

    @Column(nullable = false, columnDefinition = "text")
    var content: String = "",

    @Column(name = "cover_url", length = 300)
    var coverUrl: String? = null,

    @Column(length = 40)
    var category: String? = null,

    @Column(nullable = false, length = 20)
    var status: String = "DRAFT",

    @Column(name = "published_at")
    var publishedAt: Instant? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
