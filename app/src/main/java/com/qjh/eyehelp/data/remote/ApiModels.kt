package com.qjh.eyehelp.data.remote

import kotlinx.serialization.Serializable

/**
 * 服务端统一响应结构，对应后端的 ApiResponse。
 */
@Serializable
data class ApiEnvelope<T>(
    val success: Boolean = false,
    val data: T? = null,
    val error: ApiError? = null,
    val traceId: String? = null,
)

@Serializable
data class ApiError(
    val code: String = "",
    val message: String = "",
    val details: List<String> = emptyList(),
)

@Serializable
data class SmsSendResult(
    val expiresInSeconds: Long = 0,
    val debugCode: String? = null,
)

@Serializable
data class SmsVerifyResult(
    val registrationRequired: Boolean = false,
    val registrationToken: String? = null,
    val token: TokenResponse? = null,
)

@Serializable
data class TokenResponse(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresIn: Long = 0,
    val user: UserProfile = UserProfile(),
)

@Serializable
data class UserProfile(
    val id: Long = 0,
    val phone: String = "",
    val name: String? = null,
    val age: Int? = null,
    val sex: String? = null,
    val avatarUrl: String? = null,
    val unitIds: List<Long> = emptyList(),
    val roles: List<String> = emptyList(),
)

@Serializable
data class UserProfileUpdateBody(
    val name: String? = null,
    val age: Int? = null,
    val sex: String? = null,
)

@Serializable
data class CursorPage<T>(
    val items: List<T> = emptyList(),
    val nextCursor: String? = null,
)

@Serializable
data class AppointmentDto(
    val id: Long = 0,
    val location: String = "",
    val hospital: String = "",
    val physician: String = "",
    val type: String = "",
    val contactNumber: String = "",
    val familyMember: String = "",
    val note: String? = null,
    val scheduledAt: String = "",
    val status: String = "",
    val createdAt: String = "",
)

@Serializable
data class VisionRecordDto(
    val id: Long = 0,
    val measuredAt: String = "",
    val visualAcuityLeft: Double = 0.0,
    val visualAcuityRight: Double = 0.0,
    val correctedVisionLeft: Double? = null,
    val correctedVisionRight: Double? = null,
    val axialLengthLeft: Double? = null,
    val axialLengthRight: Double? = null,
    val intraocularPressureLeft: Double? = null,
    val intraocularPressureRight: Double? = null,
    val source: String = "MANUAL",
    val note: String? = null,
)

@Serializable
data class VisionRecordCreateBody(
    val measuredAt: String,
    val visualAcuityLeft: Double,
    val visualAcuityRight: Double,
    val correctedVisionLeft: Double? = null,
    val correctedVisionRight: Double? = null,
    val axialLengthLeft: Double? = null,
    val axialLengthRight: Double? = null,
    val intraocularPressureLeft: Double? = null,
    val intraocularPressureRight: Double? = null,
    val source: String = "MANUAL",
    val note: String? = null,
)

@Serializable
data class MessageDto(
    val id: Long = 0,
    val type: String = "",
    val title: String = "",
    val content: String = "",
    val read: Boolean = false,
    val createdAt: String = "",
)

@Serializable
data class ArticleSummaryDto(
    val id: Long = 0,
    val title: String = "",
    val summary: String = "",
    val coverUrl: String? = null,
    val publishedAt: String? = null,
)

@Serializable
data class ArticleDetailDto(
    val id: Long = 0,
    val title: String = "",
    val category: String? = null,
    val summary: String = "",
    val content: String = "",
    val coverUrl: String? = null,
    val publishedAt: String? = null,
)

@Serializable
data class PrescriptionDto(
    val id: Long = 0,
    val name: String = "",
    val function: String = "",
    val component: String = "",
    val usage: String = "",
    val dosage: String? = null,
    val fitPeople: String? = null,
    val note: String? = null,
)

@Serializable
data class VisionStandardDto(
    val id: Long = 0,
    val type: String = "",
    val title: String = "",
    val content: String = "",
)

@Serializable
data class VisionStandardTableDto(
    val code: String = "",
    val title: String = "",
    val headers: List<String> = emptyList(),
    val rows: List<List<String>> = emptyList(),
)

@Serializable
data class ClockInTaskDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val targetMinutes: Int = 10,
    val reminderTime: String? = null,
    val enabled: Boolean = true,
    val createdAt: String = "",
)

@Serializable
data class ClockInRecordDto(
    val id: Long = 0,
    val taskId: Long = 0,
    val taskTitle: String = "",
    val durationMinutes: Int = 0,
    val completedAt: String = "",
    val note: String? = null,
)

@Serializable
data class ClockInTaskCreateBody(
    val title: String,
    val description: String? = null,
    val targetMinutes: Int = 10,
    val reminderTime: String? = null,
)

@Serializable
data class ClockInRecordCreateBody(
    val durationMinutes: Int? = null,
    val note: String? = null,
)

@Serializable
data class FeedbackBody(
    val type: String,
    val content: String,
)

@Serializable
data class FeedbackDto(
    val id: Long = 0,
    val type: String = "SUGGESTION",
    val content: String = "",
    val status: String = "OPEN",
    val reply: String? = null,
    val handledAt: String? = null,
    val createdAt: String = "",
)

@Serializable
data class HealthAnswerBody(
    val questionIndex: Int,
    val yes: Boolean,
)

@Serializable
data class HealthAssessmentCreateBody(
    val answers: List<HealthAnswerBody>,
)

@Serializable
data class HealthAssessmentDto(
    val id: Long = 0,
    val score: Int = 0,
    val level: String = "",
    val createdAt: String = "",
)

@Serializable
data class HealthAssessmentStatusDto(
    val assessed: Boolean = false,
    val score: Int? = null,
    val level: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class MyopiaPredictionBody(
    val initialAge: Int,
    val initialDegree: Int,
    val intervention: String,
    val habitLevel: String,
)

@Serializable
data class MyopiaPredictionDto(
    val id: Long = 0,
    val initialAge: Int = 0,
    val initialDegree: Int = 0,
    val intervention: String = "",
    val habitLevel: String = "",
    val annualProgression: Int = 0,
    val predictedDegreeNextYear: Int = 0,
    val predictedDegreeAt18: Int = 0,
    val riskLevel: String = "",
    val ages: List<Int> = emptyList(),
    val baselineSeries: List<Int> = emptyList(),
    val predictedSeries: List<Int> = emptyList(),
    val createdAt: String = "",
)

@Serializable
data class MyopiaPredictionStatusDto(
    val predicted: Boolean = false,
    val prediction: MyopiaPredictionDto? = null,
)

@Serializable
data class SmsSendBody(
    val phone: String,
    val purpose: String,
)

@Serializable
data class SmsVerifyBody(
    val phone: String,
    val code: String,
    val purpose: String,
)

@Serializable
data class RegisterBody(
    val registrationToken: String,
    val name: String,
    val age: Int,
    val sex: String,
)

@Serializable
data class RefreshBody(
    val refreshToken: String,
)

@Serializable
data class AppointmentCreateBody(
    val location: String,
    val hospital: String,
    val physician: String,
    val type: String,
    val contactNumber: String,
    val familyMember: String,
    val scheduledAt: String,
    val note: String? = null,
)

/**
 * 业务动作类型，与服务端 SmsPurpose 保持一致。
 */
object SmsPurpose {
    const val LOGIN = "LOGIN"
    const val REGISTER = "REGISTER"
}
