package com.qjh.eyehelp.server.domain.vision

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

enum class VisionSource { MANUAL, DEVICE, CLINIC }

@Entity
@Table(name = "vision_records")
class VisionRecord(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(name = "measured_at", nullable = false)
    var measuredAt: Instant = Instant.now(),

    @Column(name = "visual_acuity_left", nullable = false)
    var visualAcuityLeft: Double = 0.0,

    @Column(name = "visual_acuity_right", nullable = false)
    var visualAcuityRight: Double = 0.0,

    @Column(name = "corrected_vision_left")
    var correctedVisionLeft: Double? = null,

    @Column(name = "corrected_vision_right")
    var correctedVisionRight: Double? = null,

    @Column(name = "axial_length_left")
    var axialLengthLeft: Double? = null,

    @Column(name = "axial_length_right")
    var axialLengthRight: Double? = null,

    @Column(name = "intraocular_pressure_left")
    var intraocularPressureLeft: Double? = null,

    @Column(name = "intraocular_pressure_right")
    var intraocularPressureRight: Double? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var source: VisionSource = VisionSource.MANUAL,

    @Column(length = 500)
    var note: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
