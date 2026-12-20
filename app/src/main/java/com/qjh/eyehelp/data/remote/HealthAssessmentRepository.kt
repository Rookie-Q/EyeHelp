package com.qjh.eyehelp.data.remote

/**
 * 健康自评：提交答案并查询最近一次等级。
 */
class HealthAssessmentRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun submit(answers: List<HealthAnswerBody>): HealthAssessmentDto =
        apiCall { api.submitHealthAssessment(HealthAssessmentCreateBody(answers)) }

    suspend fun latest(): HealthAssessmentStatusDto =
        apiCall { api.latestHealthAssessment() }
}
