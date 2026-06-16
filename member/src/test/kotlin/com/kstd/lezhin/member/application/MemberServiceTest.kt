package com.kstd.lezhin.member.application

import com.kstd.lezhin.common.error.ApiException
import com.kstd.lezhin.common.error.ErrorCode
import com.kstd.lezhin.member.domain.MemberRepository
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Test

class MemberServiceTest {
    private val repository = mockk<MemberRepository>()
    private val service = MemberService(repository)

    @Test
    fun `존재하지 않는 사용자면 MEMBER_NOT_FOUND를 던진다`() {
        every { repository.existsById(99L) } returns false
        assertThatThrownBy { service.ensureExists(99L) }
            .isInstanceOf(ApiException::class.java)
            .extracting("errorCode").isEqualTo(ErrorCode.MEMBER_NOT_FOUND)
    }

    @Test
    fun `존재하는 사용자면 통과한다`() {
        every { repository.existsById(1L) } returns true
        assertDoesNotThrow { service.ensureExists(1L) }
    }
}
