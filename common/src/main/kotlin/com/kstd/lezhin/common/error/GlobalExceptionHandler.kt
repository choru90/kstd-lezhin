package com.kstd.lezhin.common.error

import com.kstd.lezhin.common.trace.TRACE_ID
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.OffsetDateTime

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApiException(e: ApiException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        log.warn("business error: {} - {}", e.errorCode.name, e.message)
        return build(e.errorCode, e.message, request)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(e: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        log.error("unexpected error", e)
        return build(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.message, request)
    }

    private fun build(code: ErrorCode, message: String, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val body = ErrorResponse(
            timestamp = OffsetDateTime.now(),
            traceId = MDC.get(TRACE_ID) ?: "N/A",
            code = code.name,
            message = message,
            path = request.requestURI
        )
        return ResponseEntity.status(code.status).body(body)
    }
}
