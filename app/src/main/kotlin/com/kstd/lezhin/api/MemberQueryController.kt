package com.kstd.lezhin.api

import com.kstd.lezhin.api.dto.*
import com.kstd.lezhin.coupon.domain.EntryRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*

@Tag(name = "사용자 조회 API", description = "특정 사용자의 응모 상태를 조회하는 기능을 제공합니다.")
@RestController
@RequestMapping("/api/members")
class MemberQueryController(private val entryRepository: EntryRepository) {
    /** API6: 사용자 응모 현황 조회 */
    @Operation(summary = "사용자 응모 현황 조회", description = "특정 사용자가 지금까지 응모한 쿠폰 목록과 각 쿠폰에 사용한 총 코인 개수를 조회합니다.")
    @GetMapping("/{memberId}/entries")
    fun memberEntries(
        @Parameter(description = "사용자 고유 ID", example = "1")
        @PathVariable memberId: Long
    ): MemberEntriesResponse {
        val entries = entryRepository.findAllByMemberId(memberId)
        return MemberEntriesResponse(
            memberId = memberId,
            totalAppliedCoins = entries.sumOf { it.coinCount },
            entries = entries.map { MemberEntryItem(it.couponId, it.coinCount) }
        )
    }
}
