package com.qjh.eyehelp.data.remote

/**
 * 视力记录接口：键集分页查询与新增。
 */
class VisionRecordRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun listAll(limitPerPage: Int = 50, maxRecords: Int = 200): List<VisionRecordDto> {
        val records = mutableListOf<VisionRecordDto>()
        var cursor: String? = null
        do {
            val page = apiCall { api.visionRecords(cursor, limitPerPage) }
            records += page.items
            cursor = page.nextCursor
        } while (cursor != null && records.size < maxRecords)
        return records
    }

    suspend fun create(body: VisionRecordCreateBody): VisionRecordDto =
        apiCall { api.createVisionRecord(body) }
}
