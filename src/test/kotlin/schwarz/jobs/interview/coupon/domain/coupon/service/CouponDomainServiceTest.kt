package schwarz.jobs.interview.coupon.domain.coupon.service

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.BaseObject.baseBasket
import schwarz.jobs.interview.coupon.BaseObject.baseCoupon
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.exception.BadRequestException
import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException
import java.math.BigDecimal

class CouponDomainServiceTest {

    private val couponDomainService = CouponDomainService()

    @Test
    fun `Should apply coupon discount and track applied coupon`() {
        val basket = couponDomainService.applyCoupon(baseBasket.copy(), baseCoupon)

        Assertions.assertTrue(basket.applicationSuccessful)
        Assertions.assertEquals(baseCoupon.discount, basket.appliedDiscount)
        Assertions.assertEquals(listOf(baseCoupon), basket.appliedCoupons)
    }

    @Test
    fun `Should reject basket with negative value`() {
        val basket = baseBasket.copy(value = BigDecimal("-1.00"))

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponDomainService.applyCoupon(basket, baseCoupon)
        }

        Assertions.assertEquals("Can't apply coupons to a basket with negative value", exception.message)
    }

    @Test
    fun `Should reject basket below coupon minimum basket value`() {
        val basket = baseBasket.copy(value = BigDecimal("49.99"))

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponDomainService.applyCoupon(basket, baseCoupon)
        }

        Assertions.assertEquals(
            "Basket value must be greater than or equal to coupon minimum basket value",
            exception.message,
        )
    }

    @Test
    fun `Should reject coupon already applied to basket`() {
        val basket = baseBasket.copy(
            applicationSuccessful = true,
            appliedDiscount = baseCoupon.discount,
            appliedCoupons = listOf(baseCoupon),
        )

        val exception = Assertions.assertThrows(ResourceAlreadyExistsException::class.java) {
            couponDomainService.applyCoupon(basket, baseCoupon)
        }

        Assertions.assertEquals("Coupon already applied to basket", exception.message)
    }

    @Test
    fun `Should reject coupon with non-positive discount`() {
        val coupon = baseCoupon.copy(discount = BigDecimal.ZERO)

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponDomainService.validate(coupon)
        }

        Assertions.assertEquals("Discount must be a positive number", exception.message)
    }

    @Test
    fun `Should reject coupon with non-positive minimum basket value`() {
        val coupon = baseCoupon.copy(minBasketValue = BigDecimal.ZERO)

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponDomainService.validate(coupon)
        }

        Assertions.assertEquals("Minimum basket value must be a positive number", exception.message)
    }

    @Test
    fun `Should reject coupon with discount greater than minimum basket value`() {
        val coupon = Coupon(
            code = "INVALID",
            discount = BigDecimal("20.00"),
            minBasketValue = BigDecimal("10.00"),
        )

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponDomainService.validate(coupon)
        }

        Assertions.assertEquals("Discount must not be greater than minimum basket value", exception.message)
    }
}
