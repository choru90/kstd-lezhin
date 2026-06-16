package com.kstd.lezhin.coupon.application

import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import com.kstd.lezhin.coupon.domain.*
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class CouponEntryServiceTest {
    private val couponRepository = mockk<CouponRepository>(relaxed = true)
    private val entryRepository = mockk<EntryRepository>(relaxed = true)
    private val service = CouponEntryService(couponRepository, entryRepository)

    @Test
    fun `존재하지 않는 쿠폰이면 COUPON_NOT_FOUND`() {
        every { couponRepository.findById(99L) } returns java.util.Optional.empty()
        assertThatThrownBy { service.getCoupon(99L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.COUPON_NOT_FOUND)
    }

    @Test
    fun `최초 응모면 새 Entry를 coinCount로 생성한다`() {
        every { entryRepository.findByMemberIdAndCouponId(1L, 10L) } returns null
        val saved = slot<Entry>()
        every { entryRepository.save(capture(saved)) } answers { saved.captured }
        service.recordEntry(1L, 10L, 2)
        assertThat(saved.captured.coinCount).isEqualTo(2)
    }

    @Test
    fun `취소 수량이 응모 수량을 초과하면 CANCEL_EXCEEDS_APPLIED`() {
        every { entryRepository.findByMemberIdAndCouponId(1L, 10L) } returns
            Entry(memberId = 1L, couponId = 10L, coinCount = 1)
        assertThatThrownBy { service.reduceEntry(1L, 10L, 2) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.CANCEL_EXCEEDS_APPLIED)
    }
}
