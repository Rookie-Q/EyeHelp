package com.qjh.eyehelp.server

import com.qjh.eyehelp.server.common.ApiResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiResponseTest {

    @Test
    fun `ok wraps data`() {
        val response = ApiResponse.ok(mapOf("status" to "UP"))

        assertTrue(response.success)
        assertEquals("UP", response.data?.get("status"))
    }
}
