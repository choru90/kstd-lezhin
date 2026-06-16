package com.kstd.lezhin.api.dto

import io.swagger.v3.oas.annotations.media.Schema

data class CoinAcquireResponse(
    @Schema(description = "사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "획득 후 사용자가 보유한 총 코인 개수", example = "20000")
    val heldCount: Int,
    @Schema(description = "지급 가능한 시스템의 남은 코인 총량", example = "19980")
    val remaining: Int
)

data class MemberCoinResponse(
    @Schema(description = "사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "사용자가 획득하여 보유 중인 총 코인 개수", example = "20000")
    val held: Int,
    @Schema(description = "사용자가 쿠폰 응모에 소진한 총 코인 개수", example = "3")
    val applied: Int,
    @Schema(description = "사용자가 현재 추가로 응모 가능한 남은 코인 개수", example = "19997")
    val free: Int
)

data class PerMemberCoin(
    @Schema(description = "사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "사용자가 획득하여 보유 중인 총 코인 개수", example = "20000")
    val held: Int
)

data class CoinStatusResponse(
    @Schema(description = "시스템에 등록된 전체 총 코인 한도 수량", example = "20000")
    val total: Int,
    @Schema(description = "시스템에 지급 가능한 현재 잔여 코인 수량", example = "19980")
    val remaining: Int,
    @Schema(description = "시스템에서 지금까지 사용자들에게 지급(발행)한 코인 총량", example = "20")
    val issued: Int,
    @Schema(description = "각 사용자별 코인 보유 현황 리스트")
    val perMember: List<PerMemberCoin>
)

data class ApplyResponse(
    @Schema(description = "응모를 수행한 사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "응모 대상 쿠폰의 고유 ID", example = "2")
    val couponId: Long,
    @Schema(description = "응모된 쿠폰의 타입 명칭", example = "VACATION_1_DAY")
    val couponType: String,
    @Schema(description = "이번 응모에 차감(사용)된 코인 개수", example = "1")
    val coinCount: Int
)

data class CancelResponse(
    @Schema(description = "취소를 수행한 사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "취소 대상 쿠폰의 고유 ID", example = "2")
    val couponId: Long,
    @Schema(description = "취소 처리를 반영하고 해당 쿠폰에 여전히 응모 중인 잔여 코인 개수 (0이면 응모 내역 삭제됨)", example = "0")
    val coinCount: Int
)

data class MemberEntryItem(
    @Schema(description = "응모한 쿠폰의 고유 ID", example = "2")
    val couponId: Long,
    @Schema(description = "해당 쿠폰에 응모한 총 코인 개수", example = "3")
    val coinCount: Int
)

data class MemberEntriesResponse(
    @Schema(description = "사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "사용자가 모든 쿠폰에 응모한 총 코인 개수 합계", example = "3")
    val totalAppliedCoins: Int,
    @Schema(description = "사용자의 쿠폰별 응모 상세 목록")
    val entries: List<MemberEntryItem>
)

data class CouponEntryItem(
    @Schema(description = "응모한 사용자의 고유 ID", example = "1")
    val memberId: Long,
    @Schema(description = "해당 사용자가 응모한 코인 개수", example = "3")
    val coinCount: Int
)

data class CouponEntriesResponse(
    @Schema(description = "쿠폰의 고유 ID", example = "2")
    val couponId: Long,
    @Schema(description = "쿠폰의 타입 명칭", example = "VACATION_1_DAY")
    val couponType: String,
    @Schema(description = "해당 쿠폰의 총 추첨 당첨자 정원", example = "10")
    val winnerCount: Int,
    @Schema(description = "해당 쿠폰에 지금까지 응모된 총 코인 개수 합계", example = "15")
    val totalAppliedCoins: Int,
    @Schema(description = "해당 쿠폰에 참여한 총 사용자 수", example = "5")
    val participantCount: Int,
    @Schema(description = "해당 쿠폰에 대한 사용자별 응모 상세 목록")
    val entries: List<CouponEntryItem>
)
