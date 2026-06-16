package com.kstd.lezhin.coupon.domain
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "entry",
    uniqueConstraints = [UniqueConstraint(name = "uk_member_coupon", columnNames = ["member_id", "coupon_id"])]
)
class Entry(
    @Column(name = "member_id", nullable = false) val memberId: Long,
    @Column(name = "coupon_id", nullable = false) val couponId: Long,
    @Column(name = "coin_count", nullable = false) var coinCount: Int,
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long = 0,
    @Column(name = "created_at", nullable = false) val createdAt: LocalDateTime = LocalDateTime.now(),
    @Column(name = "updated_at", nullable = false) var updatedAt: LocalDateTime = LocalDateTime.now()
)
