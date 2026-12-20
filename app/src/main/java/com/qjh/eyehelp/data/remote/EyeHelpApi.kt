package com.qjh.eyehelp.data.remote

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 用户侧接口，路径与 docs/openapi.yaml 保持一致。
 */
interface EyeHelpApi {

    @POST("api/v1/auth/sms/send")
    suspend fun sendSms(@Body body: SmsSendBody): ApiEnvelope<SmsSendResult>

    @POST("api/v1/auth/sms/verify")
    suspend fun verifySms(@Body body: SmsVerifyBody): ApiEnvelope<SmsVerifyResult>

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterBody): ApiEnvelope<TokenResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(@Body body: RefreshBody): ApiEnvelope<Map<String, Boolean>>

    @GET("api/v1/me")
    suspend fun me(): ApiEnvelope<UserProfile>

    @PATCH("api/v1/me")
    suspend fun updateMe(@Body body: UserProfileUpdateBody): ApiEnvelope<UserProfile>

    @Multipart
    @POST("api/v1/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): ApiEnvelope<UserProfile>

    @GET("api/v1/appointments")
    suspend fun appointments(
        @Query("status") status: String? = null,
    ): ApiEnvelope<List<AppointmentDto>>

    @POST("api/v1/appointments")
    suspend fun createAppointment(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: AppointmentCreateBody,
    ): ApiEnvelope<AppointmentDto>

    @POST("api/v1/appointments/{id}/cancel")
    suspend fun cancelAppointment(@Path("id") appointmentId: Long): ApiEnvelope<AppointmentDto>

    @GET("api/v1/vision-records")
    suspend fun visionRecords(
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 50,
    ): ApiEnvelope<CursorPage<VisionRecordDto>>

    @POST("api/v1/vision-records")
    suspend fun createVisionRecord(
        @Body body: VisionRecordCreateBody,
    ): ApiEnvelope<VisionRecordDto>

    @GET("api/v1/messages")
    suspend fun messages(
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 50,
    ): ApiEnvelope<CursorPage<MessageDto>>

    @PATCH("api/v1/messages/{id}/read")
    suspend fun markMessageRead(@Path("id") messageId: Long): ApiEnvelope<MessageDto>

    @GET("api/v1/content/articles")
    suspend fun articles(): ApiEnvelope<List<ArticleSummaryDto>>

    @GET("api/v1/content/articles/{id}")
    suspend fun article(@Path("id") articleId: Long): ApiEnvelope<ArticleDetailDto>

    @GET("api/v1/content/prescriptions")
    suspend fun prescriptions(): ApiEnvelope<List<PrescriptionDto>>

    @GET("api/v1/content/vision-standards")
    suspend fun visionStandards(): ApiEnvelope<List<VisionStandardDto>>

    @GET("api/v1/content/vision-standard-tables")
    suspend fun visionStandardTables(): ApiEnvelope<List<VisionStandardTableDto>>

    @GET("api/v1/clock-in/tasks")
    suspend fun clockInTasks(): ApiEnvelope<List<ClockInTaskDto>>

    @POST("api/v1/clock-in/tasks")
    suspend fun createClockInTask(@Body body: ClockInTaskCreateBody): ApiEnvelope<ClockInTaskDto>

    @DELETE("api/v1/clock-in/tasks/{id}")
    suspend fun deleteClockInTask(@Path("id") taskId: Long): ApiEnvelope<Map<String, Boolean>>

    @POST("api/v1/clock-in/tasks/{id}/records")
    suspend fun clockIn(
        @Path("id") taskId: Long,
        @Body body: ClockInRecordCreateBody,
    ): ApiEnvelope<ClockInRecordDto>

    @GET("api/v1/clock-in/records")
    suspend fun clockInRecords(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): ApiEnvelope<List<ClockInRecordDto>>

    @POST("api/v1/health-assessment")
    suspend fun submitHealthAssessment(
        @Body body: HealthAssessmentCreateBody,
    ): ApiEnvelope<HealthAssessmentDto>

    @GET("api/v1/health-assessment/latest")
    suspend fun latestHealthAssessment(): ApiEnvelope<HealthAssessmentStatusDto>

    @GET("api/v1/feedback")
    suspend fun feedbackList(): ApiEnvelope<List<FeedbackDto>>

    @POST("api/v1/feedback")
    suspend fun submitFeedback(@Body body: FeedbackBody): ApiEnvelope<FeedbackDto>

    @POST("api/v1/myopia-predictions")
    suspend fun predictMyopia(
        @Body body: MyopiaPredictionBody,
    ): ApiEnvelope<MyopiaPredictionDto>

    @GET("api/v1/myopia-predictions/latest")
    suspend fun latestMyopiaPrediction(): ApiEnvelope<MyopiaPredictionStatusDto>
}

/**
 * 刷新令牌使用不带鉴权拦截器的同步调用，避免 401 递归。
 */
interface RefreshApi {

    @POST("api/v1/auth/refresh")
    fun refresh(@Body body: RefreshBody): Call<ApiEnvelope<TokenResponse>>
}
