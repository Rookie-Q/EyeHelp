package com.qjh.eyehelp.data.remote

/**
 * 意见反馈：提交反馈并查询本人反馈记录（含管理员回复）。
 */
class FeedbackRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun submit(type: String, content: String): FeedbackDto =
        apiCall { api.submitFeedback(FeedbackBody(type, content)) }

    suspend fun list(): List<FeedbackDto> =
        apiCall { api.feedbackList() }
}
