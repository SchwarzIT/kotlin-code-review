package schwarz.jobs.interview.coupon.application

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.apache.commons.lang3.RandomStringUtils
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.basket.Basket
import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import schwarz.jobs.interview.coupon.domain.basket.NegativeDiscountOnBasketValueException
import java.math.BigDecimal
import java.util.UUID
import kotlin.random.Random

class ApplyCouponUseCaseShould {

    private val random = RandomStringUtils.insecure()
    private val couponRepository = mockk<CouponRepository>()
    private val usecase = ApplyCouponUseCase(couponRepository)

    @Test
    fun `apply coupon discount to a basket`() {
        val couponCode = random.nextAlphabetic(6)
        val discount = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue = BigDecimal(Random.nextInt(51, 200))

        val basketValue = BigDecimal(Random.nextInt(1, 50))
        val basketAppliedDiscount = BigDecimal(Random.nextInt(1, 50))

        val coupon = Coupon(
            UUID.randomUUID(),
            CouponCode(couponCode),
            discount,
            minBasketValue
        )

        every { couponRepository.findByCode(CouponCode(couponCode)) } returns coupon

        val applyCouponCommand = ApplyCouponCommand(
            couponCode,
            basketValue,
            basketAppliedDiscount,
            false
        )

        val basketResult = usecase.execute(applyCouponCommand)

        verify(exactly = 1) { couponRepository.findByCode(CouponCode(couponCode)) }

        assertEquals(discount, basketResult.appliedDiscount)
    }

    @Test
    fun `return unchanged basket when its value is 0`() {
        val couponCode = random.nextAlphabetic(6)
        val discount = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue = BigDecimal(Random.nextInt(51, 200))

        val zeroBasketValue = BigDecimal(0.0)
        val basketAppliedDiscount = BigDecimal(Random.nextInt(1, 50))

        val coupon = Coupon(
            UUID.randomUUID(),
            CouponCode(couponCode),
            discount,
            minBasketValue
        )

        every { couponRepository.findByCode(CouponCode(couponCode)) } returns coupon

        val applyCouponCommand = ApplyCouponCommand(
            couponCode,
            zeroBasketValue,
            basketAppliedDiscount,
            false
        )

        val basketResult = usecase.execute(applyCouponCommand)

        verify(exactly = 1) { couponRepository.findByCode(CouponCode(couponCode)) }

        val unchangedBasket = Basket(
            zeroBasketValue,
            basketAppliedDiscount,
            false,
        )

        assertEquals(unchangedBasket.toBasketDto(), basketResult)
    }

    @Test
    fun `throw CouponNotFound exception when coupon is not found`() {
        val couponCode = random.nextAlphabetic(6)

        every { couponRepository.findByCode(CouponCode(couponCode)) } returns null

        val applyCouponCommand = ApplyCouponCommand(
            couponCode,
            BigDecimal(Random.nextInt(1, 50)),
            BigDecimal(Random.nextInt(1, 50)),
            false
        )

        assertThrows<CouponNotFoundException> {
            usecase.execute(applyCouponCommand)
        }
    }

    @Test
    fun `throw NegativeDiscountOnBasketValueException when basket has a negative value`() {
        val couponCode = random.nextAlphabetic(6)
        val discount = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue = BigDecimal(Random.nextInt(51, 200))

        val basketNegativeValue = BigDecimal(Random.nextInt(-50, -1))
        val appliedDiscount = BigDecimal(Random.nextInt(1, 50))

        val coupon = Coupon(
            UUID.randomUUID(),
            CouponCode(couponCode),
            discount,
            minBasketValue
        )

        every { couponRepository.findByCode(CouponCode(couponCode)) } returns coupon

        val applyCouponCommand = ApplyCouponCommand(
            couponCode,
            basketNegativeValue,
            appliedDiscount,
            false
        )

        assertThrows<NegativeDiscountOnBasketValueException> {
            usecase.execute(applyCouponCommand)
        }
    }
}