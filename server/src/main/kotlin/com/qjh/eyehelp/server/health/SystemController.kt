package com.qjh.eyehelp.server.health

import com.qjh.eyehelp.server.common.ApiResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class HealthPayload(
    val status: String,
    val service: String,
    val version: String,
)

@RestController
@RequestMapping("/api/v1")
class SystemController {

    @GetMapping("/health")
    fun health(): ApiResponse<HealthPayload> =
        ApiResponse.ok(
            HealthPayload(
                status = "UP",
                service = "eyehelp-server",
                version = "0.1.0",
            ),
        )
}
