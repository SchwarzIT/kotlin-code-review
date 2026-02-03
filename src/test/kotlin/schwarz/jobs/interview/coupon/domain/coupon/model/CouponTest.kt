package schwarz.jobs.interview.coupon.domain.coupon.model
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

class CouponTest {

    private val validCode = CouponCode("TEST-CODE")
    private val anyMoney = Money(BigDecimal("10.00"))

    @Test
    fun `should create coupon when discount is valid percentage`() {
        // Given
        val validDiscount = BigDecimal("15.50")

        // When
        val coupon = Coupon(
            id = null,
            code = validCode,
            discount = validDiscount,
            minBasketValue = anyMoney
        )

        // Then
        assertNotNull(coupon)
        assertEquals(validDiscount, coupon.discount)
    }

    @Test
    fun `should create coupon when discount is exactly 100 percent`() {
        // Given
        val maxDiscount = BigDecimal("100")

        // When
        val coupon = Coupon(
            code = validCode,
            discount = maxDiscount,
            minBasketValue = anyMoney
        )

        // Then
        assertEquals(maxDiscount, coupon.discount)
    }

    @Test
    fun `should create coupon when discount is just above zero`() {
        // Given
        val tinyDiscount = BigDecimal("0.01")

        // When
        val coupon = Coupon(
            code = validCode,
            discount = tinyDiscount,
            minBasketValue = anyMoney
        )

        // Then
        assertEquals(tinyDiscount, coupon.discount)
    }

    @Test
    fun `should throw exception when discount is zero`() {
        // Given
        val zeroDiscount = BigDecimal.ZERO

        // When / Then
        val exception = assertThrows<DomainRuleViolationException> {
            Coupon(
                code = validCode,
                discount = zeroDiscount,
                minBasketValue = anyMoney
            )
        }
        assertEquals("Discount must be between 0 and 100", exception.message)
    }

    @Test
    fun `should throw exception when discount is negative`() {
        // Given
        val negativeDiscount = BigDecimal("-5.00")

        // When / Then
        assertThrows<DomainRuleViolationException> {
            Coupon(
                code = validCode,
                discount = negativeDiscount,
                minBasketValue = anyMoney
            )
        }
    }

    @Test
    fun `should throw exception when discount is greater than 100`() {
        // Given
        val excessiveDiscount = BigDecimal("100.01")

        // When / Then
        assertThrows<DomainRuleViolationException> {
            Coupon(
                code = validCode,
                discount = excessiveDiscount,
                minBasketValue = anyMoney
            )
        }
    }

    @Test
    fun `should throw exception when min amount is negative`() {
        // Given
        val validDiscount = BigDecimal("15.50")

        // When / Then
        assertThrows<DomainRuleViolationException> {
            Coupon(
                code = validCode,
                discount = validDiscount,
                minBasketValue = Money(BigDecimal("-0.1"))
            )
        }
    }
}