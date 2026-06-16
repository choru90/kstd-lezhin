package com.kstd.lezhin.api

import com.kstd.lezhin.api.dto.*
import com.kstd.lezhin.application.CouponApplicationService
import com.kstd.lezhin.coupon.application.CouponEntryService
import com.kstd.lezhin.coupon.domain.EntryRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*

@Tag(name = "휴가 쿠폰 응모 API", description = "사용자가 획득한 코인을 사용하여 휴가 쿠폰에 응모하거나 응모를 취소하고, 쿠폰별 전체 응모 현황을 조회하는 기능을 제공합니다.")
@RestController
@RequestMapping("/api/coupons")
class CouponController(
    private val couponApplicationService: CouponApplicationService,
    private val couponEntryService: CouponEntryService,
    private val entryRepository: EntryRepository
) {
    /** API4: 휴가 쿠폰 응모 */
    @Operation(summary = "휴가 쿠폰 응모", description = "사용자가 지정한 쿠폰에 코인을 사용하여 1회 응모합니다. 쿠폰 타입에 따라 응모 시 필요한 코인 수량이 다릅니다.")
    @PostMapping("/{couponId}/entries")
    fun applyCoupon(
        @Parameter(description = "쿠폰 고유 ID", example = "1")
        @PathVariable couponId: Long,
        @RequestBody applyCouponRequest: ApplyCouponRequest
    ): ApplyResponse {
        val couponApplicationResult = couponApplicationService.applyCoupon(applyCouponRequest.memberId, couponId)
        return ApplyResponse(couponApplicationResult.memberId, couponApplicationResult.couponId, couponApplicationResult.couponType, couponApplicationResult.coinCount)
    }

    /** API5: 휴가 쿠폰 응모 취소 */
    @Operation(summary = "휴가 쿠폰 응모 취소", description = "사용자가 이전에 응모한 내역 중 1회 분을 취소합니다. 취소 시 사용된 코인은 즉시 반환(복구)됩니다.")
    @DeleteMapping("/{couponId}/entries")
    fun cancel(
        @Parameter(description = "쿠폰 고유 ID", example = "1")
        @PathVariable couponId: Long,
        @RequestBody cancelCouponRequest: CancelCouponRequest
    ): CancelResponse {
        val couponCancellationResult = couponApplicationService.cancel(cancelCouponRequest.memberId, couponId)
        return CancelResponse(couponCancellationResult.memberId, couponCancellationResult.couponId, couponCancellationResult.remainingCoinCount)
    }

    /** API7: 휴가 쿠폰별 전체 응모 현황 조회 */
    @Operation(summary = "휴가 쿠폰별 전체 응모 현황 조회", description = "지정한 휴가 쿠폰의 타입, 당첨 인원 수, 총 응모된 코인 수량, 참여 사용자 수 및 상세 응모 내역 리스트를 조회합니다.")
    @GetMapping("/{couponId}/entries")
    fun couponEntries(
        @Parameter(description = "쿠폰 고유 ID", example = "1")
        @PathVariable couponId: Long
    ): CouponEntriesResponse {
        val coupon = couponEntryService.getCoupon(couponId)
        val entries = entryRepository.findAllByCouponId(couponId)
        return CouponEntriesResponse(
            couponId = couponId,
            couponType = coupon.couponType.name,
            winnerCount = coupon.winnerCount,
            totalAppliedCoins = entries.sumOf { it.coinCount },
            participantCount = entries.size,
            entries = entries.map { CouponEntryItem(it.memberId, it.coinCount) }
        )
    }
}
