package com.kstd.lezhin.common.error

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest

class GlobalExceptionHandlerTest {
    private val handler = GlobalExceptionHandler()

    @Test
    fun `ApiException은 ErrorCode의 status와 code로 매핑된다`() {
        val request = MockHttpServletRequest("POST", "/api/coins")
        val response = handler.handleApiException(ApiException(ErrorCode.SOLD_OUT), request)

        assertThat(response.statusCode.value()).isEqualTo(409)
        assertThat(response.body!!.code).isEqualTo("SOLD_OUT")
        assertThat(response.body!!.path).isEqualTo("/api/coins")
    }
}
