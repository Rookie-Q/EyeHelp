package com.qjh.eyehelp.server.common

import com.qjh.eyehelp.server.auth.UnauthorizedException
import com.qjh.eyehelp.server.sms.TooManyRequestsException
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(
        exception: MethodArgumentNotValidException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        val details = exception.bindingResult.fieldErrors.map {
            "${it.field}: ${it.defaultMessage ?: "invalid"}"
        }
        return ResponseEntity.badRequest().body(
            ApiResponse.fail(
                code = "VALIDATION_ERROR",
                message = "请求参数不合法",
                traceId = request.getHeader("X-Request-Id"),
                details = details,
            ),
        )
    }

    @ExceptionHandler(UnauthorizedException::class)
    fun handleUnauthorized(
        exception: UnauthorizedException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
            ApiResponse.fail(
                code = "UNAUTHORIZED",
                message = exception.message ?: "未认证",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(TooManyRequestsException::class)
    fun handleTooManyRequests(
        exception: TooManyRequestsException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(
            ApiResponse.fail(
                code = "RATE_LIMITED",
                message = exception.message ?: "请求过于频繁",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(
        exception: NotFoundException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ApiResponse.fail(
                code = "NOT_FOUND",
                message = exception.message ?: "资源不存在",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadableBody(
        exception: HttpMessageNotReadableException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.badRequest().body(
            ApiResponse.fail(
                code = "BAD_REQUEST",
                message = "请求体格式不正确",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(
        exception: MethodArgumentTypeMismatchException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.badRequest().body(
            ApiResponse.fail(
                code = "BAD_REQUEST",
                message = "参数 ${exception.name} 格式不正确",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(
        exception: IllegalArgumentException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.badRequest().body(
            ApiResponse.fail(
                code = "BAD_REQUEST",
                message = exception.message ?: "请求不合法",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleUploadTooLarge(
        exception: MaxUploadSizeExceededException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> =
        ResponseEntity.badRequest().body(
            ApiResponse.fail(
                code = "FILE_TOO_LARGE",
                message = "上传文件过大",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(
        exception: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiResponse<Nothing>> {
        log.error("未处理异常：{} {}", request.method, request.requestURI, exception)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ApiResponse.fail(
                code = "INTERNAL_ERROR",
                message = "服务暂时不可用",
                traceId = request.getHeader("X-Request-Id"),
            ),
        )
    }

    private companion object {
        private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }
}
