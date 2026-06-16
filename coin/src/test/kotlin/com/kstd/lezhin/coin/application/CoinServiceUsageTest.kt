package com.kstd.lezhin.coin.application

import com.kstd.lezhin.coin.domain.MemberCoinHolding
import com.kstd.lezhin.coin.domain.MemberCoinHoldingRepository
import com.kstd.lezhin.coin.domain.CoinInventoryRepository
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class CoinServiceUsageTest {
    private val inventoryRepository = mockk<CoinInventoryRepository>(relaxed = true)
    private val memberCoinHoldingRepository = mockk<MemberCoinHoldingRepository>(relaxed = true)
    private val service = CoinService(inventoryRepository, memberCoinHoldingRepository)

    @Test
    fun `free보다 많이 소비하려 하면 INSUFFICIENT_COINS`() {
        val memberCoinHolding = MemberCoinHolding(memberId = 1L, held = 2, applied = 2) // free=0
        every { memberCoinHoldingRepository.findByMemberIdForUpdate(1L) } returns memberCoinHolding
        assertThatThrownBy { service.consume(1L, 1) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.INSUFFICIENT_COINS)
    }

    @Test
    fun `consume는 applied를 증가시킨다`() {
        val memberCoinHolding = MemberCoinHolding(memberId = 1L, held = 3, applied = 0)
        every { memberCoinHoldingRepository.findByMemberIdForUpdate(1L) } returns memberCoinHolding
        service.consume(1L, 2)
        assertThat(memberCoinHolding.applied).isEqualTo(2)
    }

    @Test
    fun `release는 applied를 감소시킨다`() {
        val memberCoinHolding = MemberCoinHolding(memberId = 1L, held = 3, applied = 2)
        every { memberCoinHoldingRepository.findByMemberIdForUpdate(1L) } returns memberCoinHolding
        service.release(1L, 1)
        assertThat(memberCoinHolding.applied).isEqualTo(1)
    }
}
