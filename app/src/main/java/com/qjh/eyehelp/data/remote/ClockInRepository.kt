package com.qjh.eyehelp.data.remote

/**
 * 护眼打卡：任务与记录。
 */
class ClockInRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun tasks(): List<ClockInTaskDto> = apiCall { api.clockInTasks() }

    suspend fun createTask(body: ClockInTaskCreateBody): ClockInTaskDto =
        apiCall { api.createClockInTask(body) }

    suspend fun deleteTask(taskId: Long) {
        apiCall { api.deleteClockInTask(taskId) }
    }

    suspend fun clockIn(taskId: Long, body: ClockInRecordCreateBody = ClockInRecordCreateBody()): ClockInRecordDto =
        apiCall { api.clockIn(taskId, body) }

    suspend fun records(from: String? = null, to: String? = null): List<ClockInRecordDto> =
        apiCall { api.clockInRecords(from, to) }
}
