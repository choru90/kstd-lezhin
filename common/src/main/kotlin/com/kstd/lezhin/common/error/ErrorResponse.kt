package com.kstd.lezhin.common.error

import java.time.OffsetDateTime

data class ErrorResponse(
    val timestamp: OffsetDateTime,
    val traceId: String,
    val code: String,
    val message: String,
    val path: String
)
