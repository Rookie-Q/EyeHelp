package com.qjh.eyehelp.server.domain.vision

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface VisionRecordRepository : JpaRepository<VisionRecord, Long> {

    fun countByCreatedAtGreaterThanEqual(threshold: Instant): Long

    /**
     * 第一页：按 measured_at desc, id desc 排序。
     */
    @Query(
        """
        SELECT v FROM VisionRecord v
        WHERE v.userId = :userId
        ORDER BY v.measuredAt DESC, v.id DESC
        """,
    )
    fun findFirstPage(
        @Param("userId") userId: Long,
        pageable: Pageable,
    ): List<VisionRecord>

    /**
     * 键集分页：cursorUpper 为游标毫秒的下一个毫秒，用于同毫秒内继续按 id 倒序比较。
     */
    @Query(
        """
        SELECT v FROM VisionRecord v
        WHERE v.userId = :userId
          AND (
            v.measuredAt < :cursorTime
            OR (v.measuredAt < :cursorUpper AND v.id < :cursorId)
          )
        ORDER BY v.measuredAt DESC, v.id DESC
        """,
    )
    fun findPageAfter(
        @Param("userId") userId: Long,
        @Param("cursorTime") cursorTime: Instant,
        @Param("cursorUpper") cursorUpper: Instant,
        @Param("cursorId") cursorId: Long,
        pageable: Pageable,
    ): List<VisionRecord>
}
