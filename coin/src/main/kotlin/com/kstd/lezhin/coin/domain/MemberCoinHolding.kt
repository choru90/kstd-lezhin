package com.kstd.lezhin.coin.domain

import jakarta.persistence.*

@Entity
@Table(name = "member_coin_holding")
class MemberCoinHolding(
    @Id @Column(name = "member_id") val memberId: Long,
    @Column(nullable = false) var held: Int = 0,
    @Column(nullable = false) var applied: Int = 0
) {
    /** 응모 가능한(아직 쿠폰에 쓰지 않은) 코인 수 */
    val free: Int get() = held - applied
}
