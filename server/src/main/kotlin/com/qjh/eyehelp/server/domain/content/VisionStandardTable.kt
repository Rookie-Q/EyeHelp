package com.qjh.eyehelp.server.domain.content

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/**
 * 视力标准静态表格：headers、rows 均为 JSON 文本。
 */
@Entity
@Table(name = "vision_standard_tables")
class VisionStandardTable(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, unique = true, length = 40)
    var code: String = "",

    @Column(nullable = false, length = 160)
    var title: String = "",

    @Column(nullable = false, columnDefinition = "text")
    var headers: String = "[]",

    @Column(nullable = false, columnDefinition = "text")
    var rows: String = "[]",

    @Column(name = "sort_order", nullable = false)
    var sortOrder: Int = 0,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
