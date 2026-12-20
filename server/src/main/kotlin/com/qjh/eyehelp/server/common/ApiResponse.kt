package com.qjh.eyehelp.server.common

data class ApiError(
    val code: String,
    val message: String,
    val details: List<String> = emptyList(),
)

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiError? = null,
    val traceId: String? = null,
) {
    companion object {
        fun <T> ok(data: T, traceId: String? = null): ApiResponse<T> =
            ApiResponse(success = true, data = data, traceId = traceId)

        fun <T> fail(
            code: String,
            message: String,
            traceId: String? = null,
            details: List<String> = emptyList(),
        ): ApiResponse<T> =
            ApiResponse(
                success = false,
                error = ApiError(code = code, message = message, details = details),
                traceId = traceId,
            )
    }
}
