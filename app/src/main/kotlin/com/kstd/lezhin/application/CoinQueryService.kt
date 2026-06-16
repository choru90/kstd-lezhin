package com.kstd.lezhin.application

import com.kstd.lezhin.coin.domain.MemberCoinHoldingRepository
import com.kstd.lezhin.coin.domain.CoinInventoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

data class PerMember(val memberId: Long, val held: Int)
data class CoinStatus(val total: Int, val remaining: Int, val issued: Int, val perMember: List<PerMember>)

@Service
class CoinQueryService(
    private val inventoryRepository: CoinInventoryRepository,
    private val memberCoinHoldingRepository: MemberCoinHoldingRepository
) {
    @Transactional(readOnly = true)
    fun overallStatus(): CoinStatus {
        val inv = inventoryRepository.findById(1).get()
        val perMember = memberCoinHoldingRepository.findAllHeld().map { PerMember(it.memberId, it.held) }
        return CoinStatus(inv.total, inv.remaining, inv.total - inv.remaining, perMember)
    }
}
