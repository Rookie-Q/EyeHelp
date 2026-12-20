package com.qjh.eyehelp.data.remote

/**
 * 内容类公开接口：文章、中药配伍、视力标准。
 */
class ContentRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun articles(): List<ArticleSummaryDto> = apiCall { api.articles() }

    suspend fun article(articleId: Long): ArticleDetailDto =
        apiCall { api.article(articleId) }

    suspend fun prescriptions(): List<PrescriptionDto> = apiCall { api.prescriptions() }

    suspend fun visionStandards(): List<VisionStandardDto> =
        apiCall { api.visionStandards() }

    suspend fun visionStandardTables(): List<VisionStandardTableDto> =
        apiCall { api.visionStandardTables() }
}
