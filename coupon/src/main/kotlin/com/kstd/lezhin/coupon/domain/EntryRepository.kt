package com.kstd.lezhin.coupon.domain
import org.springframework.data.jpa.repository.JpaRepository
interface EntryRepository : JpaRepository<Entry, Long> {
    fun findByMemberIdAndCouponId(memberId: Long, couponId: Long): Entry?
    fun findAllByMemberId(memberId: Long): List<Entry>
    fun findAllByCouponId(couponId: Long): List<Entry>
}
