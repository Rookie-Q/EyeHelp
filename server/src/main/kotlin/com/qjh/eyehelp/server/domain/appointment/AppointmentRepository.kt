package com.qjh.eyehelp.server.domain.appointment

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface AppointmentRepository : JpaRepository<Appointment, Long> {
    fun findByUserIdOrderByScheduledAtDesc(userId: Long): List<Appointment>
    fun findByUserIdAndStatusOrderByScheduledAtDesc(userId: Long, status: AppointmentStatus): List<Appointment>
    fun findByUserIdAndIdempotencyKey(userId: Long, idempotencyKey: String): Appointment?
    fun findByStatus(status: AppointmentStatus, pageable: Pageable): Page<Appointment>
    fun countByStatus(status: AppointmentStatus): Long
    fun findTop5ByOrderByCreatedAtDesc(): List<Appointment>
}
