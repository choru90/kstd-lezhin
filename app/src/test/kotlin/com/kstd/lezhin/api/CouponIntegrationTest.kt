package com.kstd.lezhin.api

import com.kstd.lezhin.IntegrationTestSupport
import com.kstd.lezhin.application.CouponApplicationService
import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class CouponIntegrationTest @Autowired constructor(
    private val coinService: CoinService,
    private val couponApplicationService: CouponApplicationService
) : IntegrationTestSupport() {

    @Test
    fun `응모하면 free가 줄고, 취소하면 회수되어 재응모 가능하다`() {
        repeat(2) { coinService.acquire(2L) }     // member2: held=2
        couponApplicationService.applyCoupon(2L, 1L)     // 1일권(쿠폰id=1) -> 1코인 소모
        assertThat(coinService.getBalance(2L).free).isEqualTo(1)

        // free 부족 시 응모 실패 (3일권은 2코인 필요한데 남은 free는 1)
        assertThatThrownBy { couponApplicationService.applyCoupon(2L, 2L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.INSUFFICIENT_COINS)

        // 취소 → 회수 → 다른 쿠폰 재응모
        couponApplicationService.cancel(2L, 1L)   // 1일권 취소 -> 1코인 회수
        assertThat(coinService.getBalance(2L).free).isEqualTo(2)
        couponApplicationService.applyCoupon(2L, 2L)     // 3일권(쿠폰id=2) -> 2코인 소모
        assertThat(coinService.getBalance(2L).free).isEqualTo(0)
    }
}
