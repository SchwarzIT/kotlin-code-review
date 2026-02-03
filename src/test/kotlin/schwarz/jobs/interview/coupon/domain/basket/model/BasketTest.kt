package schwarz.jobs.interview.coupon.domain.basket.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal


class BasketTest {

    @Test
    fun `should apply coupon when all requirements are met`() {
        // Given
        val initialAmount = Money(BigDecimal("100.00"))
        val basket = Basket(amount = initialAmount)

        val coupon = Coupon(
            id = CouponId(123L),
            code = CouponCode("SAVE10"),
            discount = BigDecimal("10.0"), // 10%
            minBasketValue = Money(BigDecimal("50.00"))
        )

        // When
        val updatedBasket = basket.applyCoupon(coupon)

        // Then
        assertEquals(1, updatedBasket.appliedCoupons.size)
        assertTrue(updatedBasket.hasCoupon(coupon.id!!))

        val expectedDiscount = Money(BigDecimal("10.00"))
        assertEquals(expectedDiscount, updatedBasket.totalDiscount)
        assertEquals(Money(BigDecimal("90.00")), updatedBasket.finalAmount)
    }

    @Test
    fun `should accumulate discounts when multiple coupons are applied`() {
        // Given
        val initialAmount = Money(BigDecimal("100.00"))
        val coupon1 = Coupon(
            id = CouponId(123L),
            code = CouponCode("A"),
            discount = BigDecimal("10.0"),
            minBasketValue = Money.ZERO
        )
        val coupon2 = Coupon(
            id = CouponId(456L),
            code = CouponCode("B"),
            discount = BigDecimal("20.0"),
            minBasketValue = Money.ZERO
        )

        // When
        val basket = Basket(amount = initialAmount)
            .applyCoupon(coupon1)
            .applyCoupon(coupon2)

        // Then
        assertEquals(Money(BigDecimal("30.00")), basket.totalDiscount)
        assertEquals(Money(BigDecimal("70.00")), basket.finalAmount)
        assertEquals(2, basket.appliedCoupons.size)
    }

    @Test
    fun `should throw exception when coupon has no ID`() {
        // Given
        val basket = Basket(amount = Money(BigDecimal("100.00")))
        val invalidCoupon = Coupon(
            id = null, // Edge case
            code = CouponCode("X"),
            discount = BigDecimal.TEN,
            minBasketValue = Money.ZERO
        )

        // When / Then
        val error = assertThrows<IllegalArgumentException> {
            basket.applyCoupon(invalidCoupon)
        }
        assertEquals("Coupon must have an ID", error.message)
    }

    @Test
    fun `should throw exception when coupon is already applied`() {
        // Given
        val coupon = Coupon(
            id = CouponId(987L),
            code = CouponCode("X"),
            discount = BigDecimal.TEN,
            minBasketValue = Money.ZERO
        )
        val basket = Basket(
            amount = Money(BigDecimal("100.00")),
            appliedCoupons = listOf(AppliedCoupon(coupon.id!!, coupon.code, Money(BigDecimal("10.00"))))
        )

        // When / Then
        val error = assertThrows<IllegalArgumentException> {
            basket.applyCoupon(coupon)
        }
        assertEquals("Coupon already applied", error.message)
    }

    @Test
    fun `should throw exception when basket amount is below minimum`() {
        // Given
        val basket = Basket(amount = Money(BigDecimal("40.00")))
        val expensiveCoupon = Coupon(
            id = CouponId(123L),
            code = CouponCode("RICH"),
            discount = BigDecimal.TEN,
            minBasketValue = Money(BigDecimal("50.00"))
        )

        // When / Then
        val error = assertThrows<IllegalArgumentException> {
            basket.applyCoupon(expensiveCoupon)
        }
        assertTrue(error.message!!.contains("below minimum required"))
    }

    @Test
    fun `should throw exception when basket amount is not positive`() {
        // Given
        val zeroBasket = Basket(amount = Money(BigDecimal("0.00")))
        val coupon = Coupon(
            id = CouponId(123L),
            code = CouponCode("X"),
            discount = BigDecimal.TEN,
            minBasketValue = Money.ZERO
        )

        // When / Then
        val error = assertThrows<IllegalArgumentException> {
            zeroBasket.applyCoupon(coupon)
        }
        assertTrue(error.message!!.contains("non-positive amount"))
    }
}