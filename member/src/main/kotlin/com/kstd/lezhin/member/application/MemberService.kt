package com.kstd.lezhin.member.application

import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import com.kstd.lezhin.member.domain.MemberRepository
import org.springframework.stereotype.Service

@Service
class MemberService(private val memberRepository: MemberRepository) {
    /** 사용자 존재 검증. 없으면 MEMBER_NOT_FOUND. */
    fun ensureExists(memberId: Long) {
        if (!memberRepository.existsById(memberId)) throw ApiException(ErrorCode.MEMBER_NOT_FOUND)
    }
}
