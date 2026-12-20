package com.qjh.eyehelp.server.domain.clockin

import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface ClockInTaskRepository : JpaRepository<ClockInTask, Long> {
    fun findByUserIdOrderByCreatedAtAsc(userId: Long): List<ClockInTask>
}

interface ClockInRecordRepository : JpaRepository<ClockInRecord, Long> {
    fun findByUserIdOrderByCompletedAtDesc(userId: Long): List<ClockInRecord>

    fun findByUserIdAndCompletedAtBetweenOrderByCompletedAtDesc(
        userId: Long,
        from: Instant,
        to: Instant,
    ): List<ClockInRecord>
}
