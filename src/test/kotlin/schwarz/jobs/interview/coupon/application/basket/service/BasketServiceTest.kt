package schwarz.jobs.interview.coupon.application.basket.service

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.BaseObject.baseBasket
import schwarz.jobs.interview.coupon.BaseObject.baseCoupon
import schwarz.jobs.interview.coupon.application.basket.port.output.BasketRepositoryPort
import schwarz.jobs.interview.coupon.application.coupon.service.CouponService
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.exception.BadRequestException
import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException
import schwarz.jobs.interview.coupon.domain.exception.ResourceNotFoundException
import java.math.BigDecimal
import java.util.Optional
import org.springframework.transaction.annotation.Transactional

class BasketServiceTest {

    private val basketRepositoryPort = mockk<BasketRepositoryPort>()
    private val couponService = mockk<CouponService>()
    private val basketService = BasketService(
        basketRepositoryPort = basketRepositoryPort,
        couponService = couponService,
    )

    @Test
    fun `Should apply a coupon to basket`() {
        every {
            basketRepositoryPort.findById(1)
        } returns Optional.of(baseBasket.copy())

        every {
            couponService.getCoupon("coupon1")
        } returns baseCoupon

        every {
            basketRepositoryPort.save(any())
        } answers {
            invocation.args[0] as Basket
        }

        val basket = basketService.applyCoupon(1, "coupon1")

        verify { basketRepositoryPort.findById(1) }
        verify { couponService.getCoupon("coupon1") }
        verify { basketRepositoryPort.save(basket) }
        Assertions.assertTrue(basket.applicationSuccessful)
        Assertions.assertEquals(baseCoupon.discount, basket.appliedDiscount)
        Assertions.assertEquals(listOf(baseCoupon), basket.appliedCoupons)
    }

    @Test
    fun `Should throw not found when basket does not exist`() {
        every {
            basketRepositoryPort.findById(99)
        } returns Optional.empty()

        val exception = Assertions.assertThrows(ResourceNotFoundException::class.java) {
            basketService.applyCoupon(99, "coupon1")
        }

        verify { basketRepositoryPort.findById(99) }
        verify(exactly = 0) { couponService.getCoupon(any()) }
        verify(exactly = 0) { basketRepositoryPort.save(any()) }
        Assertions.assertEquals("Basket not found with id: 99", exception.message)
    }

    @Test
    fun `Should throw when coupon is already applied to basket`() {
        val basketWithAppliedCoupon = baseBasket.copy(
            applicationSuccessful = true,
            appliedDiscount = baseCoupon.discount,
            appliedCoupons = listOf(baseCoupon),
        )
        every {
            basketRepositoryPort.findById(1)
        } returns Optional.of(basketWithAppliedCoupon)
        every {
            couponService.getCoupon("coupon1")
        } returns baseCoupon

        val exception = Assertions.assertThrows(ResourceAlreadyExistsException::class.java) {
            basketService.applyCoupon(1, "coupon1")
        }

        verify { basketRepositoryPort.findById(1) }
        verify { couponService.getCoupon("coupon1") }
        verify(exactly = 0) { basketRepositoryPort.save(any()) }
        Assertions.assertEquals("Coupon already applied to basket", exception.message)
    }

    @Test
    fun `Should throw when basket value is below coupon minimum basket value`() {
        every {
            basketRepositoryPort.findById(1)
        } returns Optional.of(baseBasket.copy(value = BigDecimal("49.99")))

        every {
            couponService.getCoupon("coupon1")
        } returns baseCoupon

        val exception = Assertions.assertThrows(BadRequestException::class.java) {
            basketService.applyCoupon(1, "coupon1")
        }

        verify { basketRepositoryPort.findById(1) }
        verify { couponService.getCoupon("coupon1") }
        verify(exactly = 0) { basketRepositoryPort.save(any()) }
        Assertions.assertEquals(
            "Basket value must be greater than or equal to coupon minimum basket value",
            exception.message,
        )
    }

    @Test
    fun `Should keep apply coupon operation transactional`() {
        val method = BasketService::class.java.getMethod(
            "applyCoupon",
            Long::class.java,
            String::class.java,
        )

        Assertions.assertNotNull(method.getAnnotation(Transactional::class.java))
    }
}
