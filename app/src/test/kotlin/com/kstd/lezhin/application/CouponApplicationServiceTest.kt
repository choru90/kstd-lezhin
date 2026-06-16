package com.kstd.lezhin.application

import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.coupon.application.CouponEntryService
import com.kstd.lezhin.coupon.domain.Coupon
import com.kstd.lezhin.coupon.domain.CouponType
import com.kstd.lezhin.member.application.MemberService
import io.mockk.*
import org.junit.jupiter.api.Test

class CouponApplicationServiceTest {
    private val memberService = mockk<MemberService>(relaxed = true)
    private val coinService = mockk<CoinService>(relaxed = true)
    private val couponEntryService = mockk<CouponEntryService>(relaxed = true)
    private val service = CouponApplicationService(memberService, coinService, couponEntryService)

    @Test
    fun `응모는 member검증 - coupon조회 - coin소비 - entry기록 순서로 호출한다`() {
        every { couponEntryService.getCoupon(10L) } returns Coupon(CouponType.THREE_DAY, 3, 2, 10L)
        service.applyCoupon(1L, 10L)
        verifyOrder {
            memberService.ensureExists(1L)
            couponEntryService.getCoupon(10L)
            coinService.consume(1L, 2)
            couponEntryService.recordEntry(1L, 10L, 2)
        }
    }

    @Test
    fun `취소는 coin반환(holding 락) 후 entry차감 순서로 호출한다`() {
        every { couponEntryService.getCoupon(10L) } returns Coupon(CouponType.THREE_DAY, 3, 2, 10L)
        every { couponEntryService.reduceEntry(1L, 10L, 2) } returns 0
        service.cancel(1L, 10L)
        verifyOrder {
            couponEntryService.getCoupon(10L)
            coinService.release(1L, 2)
            couponEntryService.reduceEntry(1L, 10L, 2)
        }
    }
}
