package com.kstd.lezhin.coupon.application

import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import com.kstd.lezhin.coupon.domain.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class CouponEntryService(
    private val couponRepository: CouponRepository,
    private val entryRepository: EntryRepository
) {
    fun getCoupon(couponId: Long): Coupon =
        couponRepository.findById(couponId).orElseThrow { ApiException(ErrorCode.COUPON_NOT_FOUND) }

    /** 응모 기록: (member,coupon) 행 coin_count += count (없으면 생성). */
    @Transactional
    fun recordEntry(memberId: Long, couponId: Long, count: Int) {
        val entry = entryRepository.findByMemberIdAndCouponId(memberId, couponId)
        if (entry == null) {
            entryRepository.save(Entry(memberId = memberId, couponId = couponId, coinCount = count))
        } else {
            entry.coinCount += count
            entry.updatedAt = LocalDateTime.now()
        }
    }

    /** 응모 취소: coin_count -= count (0이면 삭제). 반환 = 취소 후 잔여 coin_count. */
    @Transactional
    fun reduceEntry(memberId: Long, couponId: Long, count: Int): Int {
        val entry = entryRepository.findByMemberIdAndCouponId(memberId, couponId)
            ?: throw ApiException(ErrorCode.NO_ENTRY_TO_CANCEL)
        if (count > entry.coinCount) throw ApiException(ErrorCode.CANCEL_EXCEEDS_APPLIED)
        entry.coinCount -= count
        return if (entry.coinCount == 0) { entryRepository.delete(entry); 0 }
        else { entry.updatedAt = LocalDateTime.now(); entry.coinCount }
    }
}
