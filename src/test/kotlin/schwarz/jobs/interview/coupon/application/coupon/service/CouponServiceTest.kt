package schwarz.jobs.interview.coupon.application.coupon.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.BaseObject.baseCoupon
import schwarz.jobs.interview.coupon.application.coupon.port.output.CouponRepositoryPort
import schwarz.jobs.interview.coupon.domain.exception.BadRequestException
import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException
import schwarz.jobs.interview.coupon.domain.exception.ResourceNotFoundException
import java.math.BigDecimal
import java.util.Optional

class CouponServiceTest {

    private val couponRepositoryPort = mockk<CouponRepositoryPort>()
    private val couponService = CouponService(
        couponRepositoryPort = couponRepositoryPort,
    )

    @Test
    fun `Should get a coupon`() {
        every {
            couponRepositoryPort.findByCode("coupon1")
        } returns Optional.of(baseCoupon)

        val coupon = couponService.getCoupon("coupon1")

        verify { couponRepositoryPort.findByCode("coupon1") }
        Assertions.assertEquals("coupon1", coupon.code)
    }

    @Test
    fun `Should throw not found when coupon does not exist`() {
        every {
            couponRepositoryPort.findByCode("missing")
        } returns Optional.empty()

        val exception = Assertions.assertThrows(ResourceNotFoundException::class.java) {
            couponService.getCoupon("missing")
        }

        verify { couponRepositoryPort.findByCode("missing") }
        Assertions.assertEquals("Coupon not found with code: missing", exception.message)
    }

    @Test
    fun `Should create a coupon`() {
        every {
            couponRepositoryPort.findByCode(baseCoupon.code)
        } returns Optional.empty()
        every {
            couponRepositoryPort.save(baseCoupon)
        } returns baseCoupon

        val coupon = couponService.createCoupon(baseCoupon)

        verify { couponRepositoryPort.findByCode(baseCoupon.code) }
        verify { couponRepositoryPort.save(baseCoupon) }
        Assertions.assertEquals(baseCoupon, coupon)
    }

    @Test
    fun `Should reject coupon with existing code before saving`() {
        every {
            couponRepositoryPort.findByCode(baseCoupon.code)
        } returns Optional.of(baseCoupon)

        val exception = Assertions.assertThrows(ResourceAlreadyExistsException::class.java) {
            couponService.createCoupon(baseCoupon)
        }

        verify { couponRepositoryPort.findByCode(baseCoupon.code) }
        verify(exactly = 0) { couponRepositoryPort.save(any()) }
        Assertions.assertEquals("Coupon already exists with code: coupon1", exception.message)
    }

    @Test
    fun `Should reject invalid coupon before saving`() {
        val invalidCoupon = baseCoupon.copy(discount = BigDecimal("60.00"))

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            couponService.createCoupon(invalidCoupon)
        }

        verify(exactly = 0) { couponRepositoryPort.findByCode(any()) }
        verify(exactly = 0) { couponRepositoryPort.save(any()) }
        Assertions.assertEquals("Discount must not be greater than minimum basket value", exception.message)
    }

    @Test
    fun `Should get coupons`() {
        every {
            couponRepositoryPort.findByCodes(listOf("coupon1"))
        } returns listOf(baseCoupon)

        val coupons = couponService.getCoupons(listOf("coupon1"))

        verify { couponRepositoryPort.findByCodes(listOf("coupon1")) }
        Assertions.assertEquals(listOf(baseCoupon), coupons)
    }
}
