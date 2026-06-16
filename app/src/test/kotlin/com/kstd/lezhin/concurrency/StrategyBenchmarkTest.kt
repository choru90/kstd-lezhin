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

/**
 * 코인 획득 동시성 전략 비교 벤치마크.
 *  - B: 원자적 조건부 UPDATE (운영 채택, CoinService.acquire)
 *  - A: 비관적 락 SELECT ... FOR UPDATE (대조군, CoinService.acquirePessimistic)
 * 두 전략 모두 정확히 900개를 발급함을 확인하고 1000 동시 획득 처리시간을 비교한다.
 */
class StrategyBenchmarkTest @Autowired constructor(
    private val coinService: CoinService,
    private val inventoryRepository: CoinInventoryRepository
) : IntegrationTestSupport() {

    private fun runConcurrent(acquire: (Long) -> Unit): Pair<Int, Long> {
        val pool = Executors.newFixedThreadPool(64)
        val success = AtomicInteger(0)
        val start = System.currentTimeMillis()
        (1..1000).map { id ->
            pool.submit {
                try { acquire(id.toLong()); success.incrementAndGet() } catch (e: ApiException) {}
            }
        }.forEach { it.get() }
        pool.shutdown()
        return success.get() to (System.currentTimeMillis() - start)
    }

    private fun reset() {
        jdbcTemplate.update("UPDATE member_coin_holding SET held = 0, applied = 0")
        jdbcTemplate.update("UPDATE coin_inventory SET remaining = total WHERE id = 1")
    }

    @Test
    fun `B(원자 UPDATE) vs A(비관적 락) 1000 동시 획득 비교`() {
        reset()
        val (bSuccess, bMs) = runConcurrent { coinService.acquire(it) }
        assertThat(bSuccess).isEqualTo(900)

        reset()
        val (aSuccess, aMs) = runConcurrent { coinService.acquirePessimistic(it) }
        assertThat(aSuccess).isEqualTo(900)

        println("[BENCHMARK] atomic-update(B):   ${bMs}ms (issued=$bSuccess)")
        println("[BENCHMARK] pessimistic-lock(A): ${aMs}ms (issued=$aSuccess)")
    }
}
