package com.kstd.lezhin.concurrency

import com.kstd.lezhin.IntegrationTestSupport
import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.coin.domain.CoinInventoryRepository
import com.kstd.lezhin.common.error.ApiException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class CoinConcurrencyTest @Autowired constructor(
    private val coinService: CoinService,
    private val inventoryRepository: CoinInventoryRepository
) : IntegrationTestSupport() {

    @Test
    fun `1000명이 동시에 1개씩 획득해도 정확히 900개만 발급되고 음수가 없다`() {
        val threads = 1000
        val pool = Executors.newFixedThreadPool(64)
        val success = AtomicInteger(0)
        val soldOut = AtomicInteger(0)

        (1..threads).map { memberId ->
            pool.submit {
                try {
                    coinService.acquire(memberId.toLong())
                    success.incrementAndGet()
                } catch (e: ApiException) {
                    soldOut.incrementAndGet()
                }
            }
        }.forEach { it.get() }
        pool.shutdown()

        val remaining = inventoryRepository.findById(1).get().remaining
        assertThat(success.get()).isEqualTo(900)
        assertThat(soldOut.get()).isEqualTo(100)
        assertThat(remaining).isEqualTo(0)
    }

    @Test
    fun `한 사용자가 동시에 여러 번 획득해도 보유는 3을 넘지 않는다`() {
        val pool = Executors.newFixedThreadPool(16)
        val success = AtomicInteger(0)
        (1..20).map {
            pool.submit {
                try { coinService.acquire(500L); success.incrementAndGet() } catch (e: ApiException) {}
            }
        }.forEach { it.get() }
        pool.shutdown()

        assertThat(coinService.getBalance(500L).held).isEqualTo(3)
        assertThat(success.get()).isEqualTo(3)
    }
}
