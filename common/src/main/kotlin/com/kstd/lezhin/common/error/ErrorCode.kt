package com.kstd.lezhin.common.error

import org.springframework.http.HttpStatus

enum class ErrorCode(val status: HttpStatus, val message: String) {
    SOLD_OUT(HttpStatus.CONFLICT, "응모 코인이 모두 소진되었습니다."),
    MAX_COINS_PER_USER(HttpStatus.CONFLICT, "보유 가능한 코인 수(3개)를 초과했습니다."),
    INSUFFICIENT_COINS(HttpStatus.CONFLICT, "응모에 사용할 수 있는 코인이 부족합니다."),
    NO_ENTRY_TO_CANCEL(HttpStatus.CONFLICT, "취소할 응모 내역이 없습니다."),
    CANCEL_EXCEEDS_APPLIED(HttpStatus.CONFLICT, "취소 수량이 응모 수량을 초과합니다."),
    INVALID_COIN_COUNT(HttpStatus.BAD_REQUEST, "코인 수량은 1 이상이어야 합니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다."),
    COUPON_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 휴가 쿠폰입니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "내부 오류가 발생했습니다.")
}
