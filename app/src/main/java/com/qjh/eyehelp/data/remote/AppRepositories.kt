package com.qjh.eyehelp.data.remote

/**
 * 仓库统一入口：全进程复用同一组实例，避免每个页面各自 new Repository。
 */
object AppRepositories {

    val auth: AuthRepository by lazy { AuthRepository() }

    val message: MessageRepository by lazy { MessageRepository() }

    val appointment: AppointmentRepository by lazy { AppointmentRepository() }

    val content: ContentRepository by lazy { ContentRepository() }

    val visionRecord: VisionRecordRepository by lazy { VisionRecordRepository() }

    val clockIn: ClockInRepository by lazy { ClockInRepository() }

    val healthAssessment: HealthAssessmentRepository by lazy { HealthAssessmentRepository() }

    val feedback: FeedbackRepository by lazy { FeedbackRepository() }

    val myopiaPrediction: MyopiaPredictionRepository by lazy { MyopiaPredictionRepository() }
}
