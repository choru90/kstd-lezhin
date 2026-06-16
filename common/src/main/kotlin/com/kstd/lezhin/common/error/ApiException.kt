package com.kstd.lezhin.common.error

/** 도메인/응용 계층에서 던지는 비즈니스 예외. ErrorCode로 HTTP 응답 매핑. */
class ApiException(
    val errorCode: ErrorCode,
    override val message: String = errorCode.message
) : RuntimeException(message)
