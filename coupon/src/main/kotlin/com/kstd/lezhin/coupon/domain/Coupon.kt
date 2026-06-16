package com.kstd.lezhin.coupon.domain
import jakarta.persistence.*

@Entity
@Table(name = "coupon")
class Coupon(
    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_type", nullable = false, unique = true) val couponType: CouponType,
    @Column(name = "winner_count", nullable = false) val winnerCount: Int = 3,
    @Column(name = "required_coin_count", nullable = false) val requiredCoinCount: Int = 1,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long = 0
)
