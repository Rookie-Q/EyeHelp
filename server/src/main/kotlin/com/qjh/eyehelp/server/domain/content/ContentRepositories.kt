package com.qjh.eyehelp.server.domain.content

import org.springframework.data.jpa.repository.JpaRepository

interface ArticleRepository : JpaRepository<Article, Long> {
    fun findByStatusOrderByPublishedAtDesc(status: String): List<Article>
}

interface PrescriptionRepository : JpaRepository<Prescription, Long> {
    fun findAllByOrderByIdAsc(): List<Prescription>
}

interface VisionStandardRepository : JpaRepository<VisionStandard, Long> {
    fun findAllByOrderBySortOrderAscIdAsc(): List<VisionStandard>
}

interface VisionStandardTableRepository : JpaRepository<VisionStandardTable, Long> {
    fun findAllByOrderBySortOrderAscIdAsc(): List<VisionStandardTable>
}
