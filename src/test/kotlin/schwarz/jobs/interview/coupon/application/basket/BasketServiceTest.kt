package schwarz.jobs.interview.coupon.application.basket

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.basket.exceptions.BasketNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.exceptions.CouponNotApplicableException
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.basket.ports.ForFindingBaskets
import schwarz.jobs.interview.coupon.domain.basket.ports.ForStoringBaskets
import schwarz.jobs.interview.coupon.domain.coupon.exceptions.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForFindingCoupons
import schwarz.jobs.interview.coupon.domain.shared.ForLogging

class BasketServiceTest {

    private val finding = mockk<ForFindingBaskets>()
    private val storing = mockk<ForStoringBaskets>()
    private val findingCoupons = mockk<ForFindingCoupons>()
    private val logger = mockk<ForLogging>(relaxed = true)

    private val service = BasketService(finding, storing, findingCoupons, logger)

    @Test
    fun `should apply coupon when basket and coupon exist and are valid`() {
        // Given
        val basketId = BasketId(123L)
        val couponCode = CouponCode("PROMO")

        val originalBasket = mockk<Basket>()
        every { originalBasket.id } returns basketId
        val coupon = mockk<Coupon>()
        every { coupon.code } returns couponCode
        val updatedBasket = mockk<Basket>()
        val savedBasket = mockk<Basket>()

        every { finding.findById(basketId) } returns originalBasket
        every { findingCoupons.findByCode(couponCode) } returns coupon
        every { originalBasket.applyCoupon(coupon) } returns updatedBasket
        every { storing.save(updatedBasket) } returns savedBasket

        // When
        val result = service.applyCoupon(basketId, couponCode)

        // Then
        assertEquals(savedBasket, result)
        verify(exactly = 1) { storing.save(updatedBasket) }
        verify(exactly = 1) { logger.logInfo(match { it.contains("applied successfully") }) }
    }

    @Test
    fun `should throw BasketNotFoundException when basket does not exist`() {
        // Given
        val basketId = BasketId(987L)
        val couponCode = CouponCode("PROMO")

        every { finding.findById(basketId) } returns null

        // When / Then
        assertThrows<BasketNotFoundException> {
            service.applyCoupon(basketId, couponCode)
        }

        verify(exactly = 0) { storing.save(any()) }
    }

    @Test
    fun `should throw CouponNotFoundException when coupon does not exist`() {
        // Given
        val basketId = BasketId(123L)
        val couponCode = CouponCode("unknown")
        val basket = mockk<Basket>()

        every { finding.findById(basketId) } returns basket
        every { findingCoupons.findByCode(couponCode) } returns null

        // When / Then
        assertThrows<CouponNotFoundException> {
            service.applyCoupon(basketId, couponCode)
        }

        verify(exactly = 0) { storing.save(any()) }
    }

    @Test
    fun `should throw CouponNotApplicableException when domain validation fails`() {
        // Given
        val basketId = BasketId(123L)
        val couponCode = CouponCode("PROMO")

        val basket = mockk<Basket>()
        val coupon = mockk<Coupon>()
        val errorMsg = "Min basket value not reached"

        every { finding.findById(basketId) } returns basket
        every { findingCoupons.findByCode(couponCode) } returns coupon

        every { basket.applyCoupon(coupon) } throws IllegalArgumentException(errorMsg)

        // When / Then
        val exception = assertThrows<CouponNotApplicableException> {
            service.applyCoupon(basketId, couponCode)
        }

        assertEquals(errorMsg, exception.message)

        verify(exactly = 1) { logger.logError(match { it.contains("Failed to apply coupon") }) }
        verify(exactly = 0) { storing.save(any()) }
    }
}