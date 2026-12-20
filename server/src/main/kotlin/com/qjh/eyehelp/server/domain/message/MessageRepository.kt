package com.qjh.eyehelp.server.domain.message

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant

interface MessageRepository : JpaRepository<Message, Long> {

    fun countByUserIdAndIsReadFalse(userId: Long): Long

    /**
     * 第一页：按 created_at desc, id desc 排序。
     */
    @Query(
        """
        SELECT m FROM Message m
        WHERE m.userId = :userId
        ORDER BY m.createdAt DESC, m.id DESC
        """,
    )
    fun findFirstPage(
        @Param("userId") userId: Long,
        pageable: Pageable,
    ): List<Message>

    /**
     * 键集分页：cursorUpper 为游标毫秒的下一个毫秒，用于同毫秒内继续按 id 倒序比较。
     */
    @Query(
        """
        SELECT m FROM Message m
        WHERE m.userId = :userId
          AND (
            m.createdAt < :cursorTime
            OR (m.createdAt < :cursorUpper AND m.id < :cursorId)
          )
        ORDER BY m.createdAt DESC, m.id DESC
        """,
    )
    fun findPageAfter(
        @Param("userId") userId: Long,
        @Param("cursorTime") cursorTime: Instant,
        @Param("cursorUpper") cursorUpper: Instant,
        @Param("cursorId") cursorId: Long,
        pageable: Pageable,
    ): List<Message>
}
