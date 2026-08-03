package schwarz.jobs.interview.coupon.domain.coupon

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class CouponCodeTest {

    @Test
    fun `should create a valid coupon code`() {
        val code = CouponCode("SUMMER20")
        assertEquals("SUMMER20", code.value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "   "])
    fun `should reject blank coupon code`(blank: String) {
        assertThrows<IllegalArgumentException> { CouponCode(blank) }
    }
}
