package com.kstd.lezhin.coin.application

import com.kstd.lezhin.coin.domain.MemberCoinHolding
import com.kstd.lezhin.coin.domain.MemberCoinHoldingRepository
import com.kstd.lezhin.coin.domain.CoinInventory
import com.kstd.lezhin.coin.domain.CoinInventoryRepository
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class CoinServiceTest {
    private val inventoryRepository = mockk<CoinInventoryRepository>(relaxed = true)
    private val memberCoinHoldingRepository = mockk<MemberCoinHoldingRepository>(relaxed = true)
    private val service = CoinService(inventoryRepository, memberCoinHoldingRepository)

    @Test
    fun `한도 초과면 MAX_COINS_PER_USER를 던진다`() {
        every { memberCoinHoldingRepository.incrementHeldIfUnderLimit(1L) } returns 0
        assertThatThrownBy { service.acquire(1L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.MAX_COINS_PER_USER)
    }

    @Test
    fun `재고 소진이면 SOLD_OUT을 던진다`() {
        every { memberCoinHoldingRepository.incrementHeldIfUnderLimit(1L) } returns 1
        every { inventoryRepository.decrementIfAvailable() } returns 0
        assertThatThrownBy { service.acquire(1L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.SOLD_OUT)
    }
}
