package com.kstd.lezhin.coin.application

import com.kstd.lezhin.coin.domain.MemberCoinHoldingRepository
import com.kstd.lezhin.coin.domain.CoinInventoryRepository
import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class CoinBalance(val memberId: Long, val held: Int, val applied: Int, val free: Int)
data class CoinAcquireResult(val memberId: Long, val held: Int, val remaining: Int)

@Service
class CoinService(
    private val inventoryRepository: CoinInventoryRepository,
    private val memberCoinHoldingRepository: MemberCoinHoldingRepository
) {
    /**
     * 코인 1개 획득. 두 단계 모두 원자적 조건부 UPDATE:
     *  1) holding.held 증가(held<3) → 사용자 한도 가드
     *  2) inventory.remaining 차감(remaining>=1) → 전역 재고 가드(음수 차단)
     * 2단계 실패 시 트랜잭션 롤백으로 1단계도 취소된다.
     */
    @Transactional
    fun acquire(memberId: Long): CoinAcquireResult {
        if (memberCoinHoldingRepository.incrementHeldIfUnderLimit(memberId) == 0) {
            throw ApiException(ErrorCode.MAX_COINS_PER_USER)
        }
        if (inventoryRepository.decrementIfAvailable() == 0) {
            throw ApiException(ErrorCode.SOLD_OUT) // 롤백 → held 증가 취소
        }
        val memberCoinHolding = memberCoinHoldingRepository.findById(memberId).get()
        val remaining = inventoryRepository.findById(1).get().remaining
        return CoinAcquireResult(memberId, memberCoinHolding.held, remaining)
    }

    @Transactional(readOnly = true)
    fun getBalance(memberId: Long): CoinBalance {
        val memberCoinHolding = memberCoinHoldingRepository.findById(memberId)
            .orElseThrow { ApiException(ErrorCode.MEMBER_NOT_FOUND) }
        return CoinBalance(memberId, memberCoinHolding.held, memberCoinHolding.applied, memberCoinHolding.free)
    }

    /** 쿠폰 응모용 코인 소비. holding row 비관적 락으로 사용자별 직렬화. */
    @Transactional
    fun consume(memberId: Long, count: Int) {
        val memberCoinHolding = memberCoinHoldingRepository.findByMemberIdForUpdate(memberId)
            ?: throw ApiException(ErrorCode.MEMBER_NOT_FOUND)
        if (memberCoinHolding.free < count) throw ApiException(ErrorCode.INSUFFICIENT_COINS)
        memberCoinHolding.applied += count
    }

    /** 응모 취소 시 코인 반환. holding row 비관적 락. */
    @Transactional
    fun release(memberId: Long, count: Int) {
        val memberCoinHolding = memberCoinHoldingRepository.findByMemberIdForUpdate(memberId)
            ?: throw ApiException(ErrorCode.MEMBER_NOT_FOUND)
        memberCoinHolding.applied = (memberCoinHolding.applied - count).coerceAtLeast(0)
    }

    /**
     * [대조군 — 벤치마크 비교용] 비관적 락(SELECT ... FOR UPDATE) 기반 코인 획득.
     * 운영 경로는 원자적 조건부 UPDATE 방식인 acquire()를 사용한다.
     * 본 메서드는 README의 B(원자 UPDATE) vs A(비관적 락) 성능 비교를 위해서만 존재한다.
     * 사용자 한도(held<3) 가드는 acquire()와 동일하게 유지하고, 전역 재고 접근만 비관적 락으로 바꿔 공정 비교한다.
     */
    @Transactional
    fun acquirePessimistic(memberId: Long): CoinAcquireResult {
        if (memberCoinHoldingRepository.incrementHeldIfUnderLimit(memberId) == 0) {
            throw ApiException(ErrorCode.MAX_COINS_PER_USER)
        }
        val inventory = inventoryRepository.findForUpdate()
        if (inventory.remaining < 1) throw ApiException(ErrorCode.SOLD_OUT)
        inventory.remaining -= 1
        val memberCoinHolding = memberCoinHoldingRepository.findById(memberId).get()
        return CoinAcquireResult(memberId, memberCoinHolding.held, inventory.remaining)
    }
}
