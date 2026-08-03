package schwarz.jobs.interview.coupon.application

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.apache.commons.lang3.RandomStringUtils
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.math.BigDecimal
import java.util.UUID
import kotlin.random.Random

class FindCouponsUseCaseShould {

    private val random = RandomStringUtils.insecure()
    private val couponRepository = mockk<CouponRepository>()
    private val usecase = FindCouponsUseCase(couponRepository)

    @Test
    fun `return all coupons when codes is null`() {
        val coupons = listOf(aCoupon(), aCoupon())
        every { couponRepository.findAll() } returns coupons

        val result = usecase.execute(FindCouponsQuery(null))

        verify(exactly = 1) { couponRepository.findAll() }
        assertEquals(coupons.map { it.toCouponDto() }, result)
    }

    @Test
    fun `return empty list when findAll returns no coupons`() {
        every { couponRepository.findAll() } returns emptyList()

        val result = usecase.execute(FindCouponsQuery(null))

        verify(exactly = 1) { couponRepository.findAll() }
        assertEquals(emptyList<Any>(), result)
    }

    @Test
    fun `return coupons matching the given codes`() {
        val codes = listOf(random.nextAlphabetic(6), random.nextAlphabetic(6))
        val coupons = codes.map { aCoupon(code = it) }
        every { couponRepository.findByCodes(codes.map(::CouponCode)) } returns coupons

        val result = usecase.execute(FindCouponsQuery(codes))

        verify(exactly = 1) { couponRepository.findByCodes(codes.map(::CouponCode)) }
        assertEquals(coupons.map { it.toCouponDto() }, result)
    }

    @Test
    fun `return empty list when no coupons match given codes`() {
        val codes = listOf(random.nextAlphabetic(6))
        every { couponRepository.findByCodes(codes.map(::CouponCode)) } returns emptyList()

        val result = usecase.execute(FindCouponsQuery(codes))

        verify(exactly = 1) { couponRepository.findByCodes(codes.map(::CouponCode)) }
        assertEquals(emptyList<Any>(), result)
    }

    private fun aCoupon(code: String = random.nextAlphabetic(6)) = Coupon(
        couponId = UUID.randomUUID(),
        code = CouponCode(code),
        discount = BigDecimal(Random.nextInt(1, 50)),
        minBasketValue = BigDecimal(Random.nextInt(51, 200)),
    )
}
