package schwarz.jobs.interview.coupon.domain.shared.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun `should create money when scale is valid (less than or equal to 2)`() {
        // Given / When
        val moneyZeroScale = Money(BigDecimal("10"))
        val moneyTwoScale = Money(BigDecimal("10.55"))

        // Then
        assertNotNull(moneyZeroScale)
        assertNotNull(moneyTwoScale)
    }

    @Test
    fun `should throw DomainRuleViolationException when scale is greater than 2`() {
        // Given
        val invalidAmount = BigDecimal("10.999")

        // When / Then
        val exception = assertThrows<DomainRuleViolationException> {
            Money(invalidAmount)
        }
        assertEquals("Money can have at most 2 decimal places", exception.message)
    }


    @Test
    fun `should add two money objects correctly`() {
        // Given
        val m1 = Money(BigDecimal("10.50"))
        val m2 = Money(BigDecimal("20.00"))

        // When
        val result = m1 + m2

        // Then
        assertEquals(BigDecimal("30.50"), result.amount)
    }

    @Test
    fun `should subtract two money objects correctly`() {
        // Given
        val m1 = Money(BigDecimal("50.00"))
        val m2 = Money(BigDecimal("10.00"))

        // When
        val result = m1 - m2

        // Then
        assertEquals(BigDecimal("40.00"), result.amount)
    }

    @Test
    fun `should multiply money by scalar correctly`() {
        // Given
        val money = Money(BigDecimal("10.00"))
        val multiplier = BigDecimal("2")

        // When
        val result = money * multiplier

        // Then
        assertEquals(BigDecimal("20.00"), result.amount)
    }

    @Test
    fun `should compare money correctly ignoring scale`() {
        // Given
        val m1 = Money(BigDecimal("10"))
        val m2 = Money(BigDecimal("10.00"))
        val m3 = Money(BigDecimal("20"))

        // When / Then
        assertTrue(m1.compareTo(m2) == 0)
        assertTrue(m3 > m1)
        assertTrue(m1 < m3)
    }

    @Test
    fun `should identify positive values correctly`() {
        // Given
        val positive = Money(BigDecimal("0.01"))
        val zero = Money(BigDecimal("0.00"))
        val negative = Money(BigDecimal("-10.00"))

        // When / Then
        assertTrue(positive.isPositive())
        assertFalse(zero.isPositive())
        assertFalse(negative.isPositive())
    }

    @Test
    fun `should verify zero constant structure`() {
        // Given / When
        val zero = Money.ZERO

        // Then
        assertEquals(BigDecimal.ZERO, zero.amount)
        assertFalse(zero.isPositive())
    }
}