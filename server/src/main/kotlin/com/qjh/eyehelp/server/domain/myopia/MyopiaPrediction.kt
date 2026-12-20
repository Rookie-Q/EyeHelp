package com.qjh.eyehelp.server.domain.myopia

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "myopia_predictions")
class MyopiaPrediction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "user_id", nullable = false)
    var userId: Long = 0,

    @Column(name = "initial_age", nullable = false)
    var initialAge: Int = 6,

    @Column(name = "initial_degree", nullable = false)
    var initialDegree: Int = 0,

    /** 干预手段枚举名：VISION_TRAINING / ORTHOKERATOLOGY / AXIAL_CONTROL / COMPREHENSIVE。 */
    @Column(nullable = false, length = 32)
    var intervention: String = "",

    /** 用眼习惯枚举名：EXCELLENT / GOOD / FAIR / POOR。 */
    @Column(name = "habit_level", nullable = false, length = 16)
    var habitLevel: String = "",

    @Column(name = "annual_progression", nullable = false)
    var annualProgression: Int = 0,

    @Column(name = "predicted_degree_next_year", nullable = false)
    var predictedDegreeNextYear: Int = 0,

    @Column(name = "predicted_degree_at18", nullable = false)
    var predictedDegreeAt18: Int = 0,

    @Column(name = "risk_level", nullable = false, length = 8)
    var riskLevel: String = "",

    /** 6-18 岁无干预基准度数，逗号分隔。 */
    @Column(name = "baseline_series", nullable = false, columnDefinition = "text")
    var baselineSeries: String = "",

    /** 6-18 岁干预后预测度数，逗号分隔。 */
    @Column(name = "predicted_series", nullable = false, columnDefinition = "text")
    var predictedSeries: String = "",

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
