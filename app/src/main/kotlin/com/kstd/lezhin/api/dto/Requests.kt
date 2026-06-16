package com.kstd.lezhin.api.dto

import io.swagger.v3.oas.annotations.media.Schema

data class AcquireCoinRequest(
    @Schema(description = "코인을 획득할 사용자의 고유 ID", example = "1")
    val memberId: Long
)

data class ApplyCouponRequest(
    @Schema(description = "쿠폰에 응모할 사용자의 고유 ID", example = "1")
    val memberId: Long
)

data class CancelCouponRequest(
    @Schema(description = "응모를 취소할 사용자의 고유 ID", example = "1")
    val memberId: Long
)
