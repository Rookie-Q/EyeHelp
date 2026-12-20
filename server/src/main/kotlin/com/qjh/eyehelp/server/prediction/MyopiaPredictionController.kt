package com.qjh.eyehelp.server.prediction

import com.qjh.eyehelp.server.auth.Actors
import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.domain.myopia.MyopiaPrediction
import com.qjh.eyehelp.server.domain.myopia.MyopiaPredictionRepository
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import kotlin.math.max
import kotlin.math.roundToInt

enum class Intervention { VISION_TRAINING, ORTHOKERATOLOGY, AXIAL_CONTROL, COMPREHENSIVE }

enum class HabitLevel { EXCELLENT, GOOD, FAIR, POOR }

data class MyopiaPredictionRequest(
    @field:Min(6) @field:Max(16) val initialAge: Int = 6,
    @field:Min(0) @field:Max(1000) val initialDegree: Int = 0,
    val intervention: Intervention = Intervention.COMPREHENSIVE,
    val habitLevel: HabitLevel = HabitLevel.GOOD,
)

data class MyopiaPredictionView(
    val id: Long,
    val initialAge: Int,
    val initialDegree: Int,
    val intervention: String,
    val habitLevel: String,
    val annualProgression: Int,
    val predictedDegreeNextYear: Int,
    val predictedDegreeAt18: Int,
    val riskLevel: String,
    val ages: List<Int>,
    val baselineSeries: List<Int>,
    val predictedSeries: List<Int>,
    val createdAt: Instant,
)

data class MyopiaPredictionStatus(
    val predicted: Boolean,
    val prediction: MyopiaPredictionView? = null,
)

/**
 * 近视预测：服务端根据初始年龄、度数、干预手段与用眼习惯计算年度进展并保存。
 */
@RestController
@RequestMapping("/api/v1/myopia-predictions")
@Transactional(readOnly = true)
@Validated
class MyopiaPredictionController(
    private val myopiaPredictionRepository: MyopiaPredictionRepository,
) {

    private val ages = (6..18).toList()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    fun predict(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: MyopiaPredictionRequest,
    ): ApiResponse<MyopiaPredictionView> {
        val baselineAnnual = baselineAnnualProgression(request.initialDegree)
        val annual = roundToFive(
            baselineAnnual * habitFactor(request.habitLevel) * interventionFactor(request.intervention),
        )
        val baselineSeries = series(request.initialAge, request.initialDegree, baselineAnnual)
        val predictedSeries = series(request.initialAge, request.initialDegree, annual)
        val degreeAt18 = predictedSeries.last()

        val prediction = myopiaPredictionRepository.save(
            MyopiaPrediction(
                userId = Actors.requireUserId(jwt.subject),
                initialAge = request.initialAge,
                initialDegree = request.initialDegree,
                intervention = request.intervention.name,
                habitLevel = request.habitLevel.name,
                annualProgression = annual,
                predictedDegreeNextYear = request.initialDegree + annual,
                predictedDegreeAt18 = degreeAt18,
                riskLevel = riskLevelOf(degreeAt18),
                baselineSeries = baselineSeries.joinToString(","),
                predictedSeries = predictedSeries.joinToString(","),
            ),
        )
        return ApiResponse.ok(prediction.toView())
    }

    @GetMapping("/latest")
    fun latest(@AuthenticationPrincipal jwt: Jwt): ApiResponse<MyopiaPredictionStatus> {
        val userId = Actors.requireUserId(jwt.subject)
        val prediction = myopiaPredictionRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
            ?: return ApiResponse.ok(MyopiaPredictionStatus(predicted = false))
        return ApiResponse.ok(MyopiaPredictionStatus(predicted = true, prediction = prediction.toView()))
    }

    /**
     * 度数越高，未干预的年度进展越慢（低度近视为发育性增长）。
     */
    private fun baselineAnnualProgression(initialDegree: Int): Int = when {
        initialDegree < 100 -> 25
        initialDegree < 300 -> 50
        else -> 75
    }

    private fun habitFactor(habitLevel: HabitLevel): Double = when (habitLevel) {
        HabitLevel.EXCELLENT -> 0.8
        HabitLevel.GOOD -> 1.0
        HabitLevel.FAIR -> 1.2
        HabitLevel.POOR -> 1.4
    }

    private fun interventionFactor(intervention: Intervention): Double = when (intervention) {
        Intervention.VISION_TRAINING -> 0.85
        Intervention.ORTHOKERATOLOGY -> 0.7
        Intervention.AXIAL_CONTROL -> 0.75
        Intervention.COMPREHENSIVE -> 0.6
    }

    private fun roundToFive(value: Double): Int = (value / 5).roundToInt() * 5

    private fun series(initialAge: Int, initialDegree: Int, annual: Int): List<Int> =
        ages.map { age -> initialDegree + annual * max(0, age - initialAge) }

    private fun riskLevelOf(degreeAt18: Int): String = when {
        degreeAt18 < 300 -> "低"
        degreeAt18 < 600 -> "中"
        else -> "高"
    }

    private fun MyopiaPrediction.toView() = MyopiaPredictionView(
        id = requireNotNull(id),
        initialAge = initialAge,
        initialDegree = initialDegree,
        intervention = intervention,
        habitLevel = habitLevel,
        annualProgression = annualProgression,
        predictedDegreeNextYear = predictedDegreeNextYear,
        predictedDegreeAt18 = predictedDegreeAt18,
        riskLevel = riskLevel,
        ages = ages,
        baselineSeries = baselineSeries.split(",").map { it.toInt() },
        predictedSeries = predictedSeries.split(",").map { it.toInt() },
        createdAt = createdAt,
    )
}
