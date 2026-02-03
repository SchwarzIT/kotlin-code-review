package schwarz.jobs.interview.coupon.application.coupon

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForFindingCoupons
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForStoringCoupons
import schwarz.jobs.interview.coupon.domain.shared.ForLogging
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

class CouponServiceTest {

    private val finding = mockk<ForFindingCoupons>()
    private val storing = mockk<ForStoringCoupons>()
    private val logger = mockk<ForLogging>(relaxed = true)

    private val service = CouponService(finding, storing, logger)

    @Test
    fun `should create coupon when it does not exist`() {
        // Given
        val code = CouponCode("PROMO2024")
        val discount = BigDecimal("10.0")
        val minBasket = Money(BigDecimal("50.0"))

        val couponSlot = slot<Coupon>()
        val storedCoupon = mockk<Coupon>()

        every { finding.findByCode(code) } returns null
        every { storing.store(capture(couponSlot)) } returns storedCoupon

        // When
        val result = service.createCoupon(code, discount, minBasket)

        // Then
        Assertions.assertEquals(storedCoupon, result)

        with(couponSlot.captured) {
            Assertions.assertEquals(code, this.code)
            Assertions.assertEquals(discount, this.discount)
            Assertions.assertEquals(minBasket, this.minBasketValue)
        }

        verify(exactly = 1) { storing.store(any()) }
        verify(exactly = 1) { logger.logInfo(match { it.contains("created") }) }
    }

    @Test
    fun `should return existing coupon when creating duplicate`() {
        // Given
        val code = CouponCode("EXISTING")
        val existingCoupon = mockk<Coupon>()

        every { finding.findByCode(code) } returns existingCoupon

        // When
        val result = service.createCoupon(code, BigDecimal.TEN, Money(BigDecimal.TEN))

        // Then
        Assertions.assertEquals(existingCoupon, result)

        verify(exactly = 0) { storing.store(any()) }
        verify(exactly = 1) { logger.logWarning(match { it.contains("already exists") }) }
    }

    @Test
    fun `should get coupons when codes list is valid`() {
        // Given
        val codes = listOf(CouponCode("A"), CouponCode("B"))
        val expectedCoupons = listOf(mockk<Coupon>(), mockk<Coupon>())

        every { finding.findByCodes(codes) } returns expectedCoupons

        // When
        val result = service.getCoupons(codes)

        // Then
        Assertions.assertEquals(expectedCoupons, result)
        verify(exactly = 1) { finding.findByCodes(codes) }
    }

    @Test
    fun `should return empty list when requesting empty codes`() {
        // Given
        val codes = emptyList<CouponCode>()

        // When
        val result = service.getCoupons(codes)

        // Then
        Assertions.assertTrue(result.isEmpty())

        verify(exactly = 0) { finding.findByCodes(any()) }
        verify(exactly = 1) { logger.logWarning(match { it.contains("empty coupon list") }) }
    }
}