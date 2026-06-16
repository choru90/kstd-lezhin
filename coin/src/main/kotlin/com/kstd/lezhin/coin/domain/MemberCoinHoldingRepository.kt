package com.kstd.lezhin.coin.domain

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface MemberCoinHoldingRepository : JpaRepository<MemberCoinHolding, Long> {
    /**
     * 원자적 증가. held < 3 조건으로 1인 한도 초과를 원천 차단한다.
     * 반환값 1 = 성공, 0 = 한도 초과(MAX_COINS_PER_USER).
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE MemberCoinHolding h SET h.held = h.held + 1 WHERE h.memberId = :memberId AND h.held < 3")
    fun incrementHeldIfUnderLimit(@Param("memberId") memberId: Long): Int

    /** 응모/취소용 비관적 쓰기 락 조회 (사용자별 직렬화 지점). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM MemberCoinHolding h WHERE h.memberId = :memberId")
    fun findByMemberIdForUpdate(@Param("memberId") memberId: Long): MemberCoinHolding?

    /** held > 0 인 사용자별 보유 현황 (전체 코인 현황 조회용). */
    @Query("SELECT h FROM MemberCoinHolding h WHERE h.held > 0 ORDER BY h.memberId")
    fun findAllHeld(): List<MemberCoinHolding>
}
