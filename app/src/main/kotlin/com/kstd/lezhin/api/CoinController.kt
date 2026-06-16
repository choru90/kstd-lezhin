package com.kstd.lezhin.api

import com.kstd.lezhin.api.dto.*
import com.kstd.lezhin.application.CoinQueryService
import com.kstd.lezhin.coin.application.CoinService
import com.kstd.lezhin.member.application.MemberService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@Tag(name = "응모 코인 관리 API", description = "사용자의 응모용 코인 획득, 잔액 조회 및 시스템 전체의 코인 발행/보유 현황을 조회하는 기능을 제공합니다.")
@RestController
@RequestMapping("/api")
class CoinController(
    private val coinService: CoinService,
    private val coinQueryService: CoinQueryService,
    private val memberService: MemberService
) {
    /** API1: 응모 코인 획득 */
    @Operation(summary = "응모 코인 획득", description = "신규 사용자가 1회에 한하여 응모용 코인(기본 20,000개)을 획득합니다. 이미 획득한 사용자는 에러가 발생합니다.")
    @PostMapping("/coins")
    @ResponseStatus(HttpStatus.CREATED)
    fun acquire(@RequestBody acquireCoinRequest: AcquireCoinRequest): CoinAcquireResponse {
        memberService.ensureExists(acquireCoinRequest.memberId)
        val coinAcquireResult = coinService.acquire(acquireCoinRequest.memberId)
        return CoinAcquireResponse(coinAcquireResult.memberId, coinAcquireResult.held, coinAcquireResult.remaining)
    }

    /** API2: 사용자 응모 코인 수량 조회 */
    @Operation(summary = "사용자 응모 코인 수량 조회", description = "특정 사용자가 보유한 총 코인 수량, 응모 완료 수량, 응모 가능한 남은 수량을 조회합니다.")
    @GetMapping("/members/{memberId}/coins")
    fun memberCoins(
        @Parameter(description = "사용자 고유 ID", example = "1")
        @PathVariable memberId: Long
    ): MemberCoinResponse {
        val coinBalance = coinService.getBalance(memberId)
        return MemberCoinResponse(coinBalance.memberId, coinBalance.held, coinBalance.applied, coinBalance.free)
    }

    /** API3: 전체 응모 코인 현황 조회 */
    @Operation(summary = "전체 응모 코인 현황 조회", description = "시스템에 등록된 전체 코인 수량(총량, 남은 수량, 발행된 수량) 및 사용자별 코인 보유 수량을 조회합니다.")
    @GetMapping("/coins")
    fun overall(): CoinStatusResponse {
        val overallCoinStatus = coinQueryService.overallStatus()
        return CoinStatusResponse(overallCoinStatus.total, overallCoinStatus.remaining, overallCoinStatus.issued, overallCoinStatus.perMember.map { PerMemberCoin(it.memberId, it.held) })
    }
}
