package com.kstd.lezhin.application

import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import com.kstd.lezhin.coupon.application.CouponEntryService
import com.kstd.lezhin.member.application.MemberService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class ApplyResult(val memberId: Long, val couponId: Long, val couponType: String, val coinCount: Int)
data class CancelResult(val memberId: Long, val couponId: Long, val remainingCoinCount: Int)

/**
 * 합성 루트 오케스트레이터. 도메인 서비스를 조합하며 트랜잭션 경계를 소유한다.
 * 도메인끼리는 서로를 모르고, 여기서만 조합된다. (MSA 분리 시 Saga 오케스트레이터가 되는 자리)
 */
@Service
class CouponApplicationService(
    private val memberService: MemberService,
    private val coinService: CoinService,
    private val couponEntryService: CouponEntryService
) {
    @Transactional
    fun applyCoupon(memberId: Long, couponId: Long): ApplyResult {
        memberService.ensureExists(memberId)
        val coupon = couponEntryService.getCoupon(couponId)
        val coinCount = coupon.requiredCoinCount
        coinService.consume(memberId, coinCount)         // 비관적 락 + free 검증
        couponEntryService.recordEntry(memberId, couponId, coinCount)
        return ApplyResult(memberId, couponId, coupon.couponType.name, coinCount)
    }

    @Transactional
    fun cancel(memberId: Long, couponId: Long): CancelResult {
        // 락 순서를 apply와 동일하게 holding→entry로 통일하여 데드락을 차단한다.
        // release(holding 락)를 먼저 수행하고, reduceEntry 검증 실패 시 @Transactional 롤백이 정합성을 보장한다.
        val coupon = couponEntryService.getCoupon(couponId)
        val coinCount = coupon.requiredCoinCount
        coinService.release(memberId, coinCount)
        val remaining = couponEntryService.reduceEntry(memberId, couponId, coinCount)
        return CancelResult(memberId, couponId, remaining)
    }
}
