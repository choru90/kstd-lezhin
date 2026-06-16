package com.kstd.lezhin.api

import com.kstd.lezhin.IntegrationTestSupport
import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class CoinIntegrationTest @Autowired constructor(
    private val coinService: CoinService
) : IntegrationTestSupport() {

    @Test
    fun `코인 획득 시 보유는 증가하고 한도 3을 넘지 않는다`() {
        repeat(3) { coinService.acquire(1L) }
        assertThat(coinService.getBalance(1L).held).isEqualTo(3)

        assertThatThrownBy { coinService.acquire(1L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.MAX_COINS_PER_USER)
    }
}
