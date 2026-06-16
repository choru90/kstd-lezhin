package com.kstd.lezhin.coin.domain

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface CoinInventoryRepository : JpaRepository<CoinInventory, Long> {
    /**
     * 원자적 차감. remaining >= 1 조건으로 음수 발생을 원천 차단한다.
     * 반환값 1 = 차감 성공, 0 = 소진(SOLD_OUT). 단일 row가 전역 직렬화 지점.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE CoinInventory c SET c.remaining = c.remaining - 1 WHERE c.id = 1 AND c.remaining >= 1")
    fun decrementIfAvailable(): Int

    /** [대조군 — 벤치마크 비교용] 비관적 쓰기 락으로 재고 row를 조회한다. */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CoinInventory c WHERE c.id = 1")
    fun findForUpdate(): CoinInventory
}
