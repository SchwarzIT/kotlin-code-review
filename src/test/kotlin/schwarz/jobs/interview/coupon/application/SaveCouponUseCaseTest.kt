package schwarz.jobs.interview.coupon.application

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponAlreadyExists
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.SaveCouponFailed
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.math.BigDecimal
import java.util.UUID

class SaveCouponUseCaseTest {

    private val repository = mockk<CouponRepository>()
    private val useCase = SaveCouponUseCase(repository)

    @Test
    fun `should save and creates a coupon when command is valid`() {
        val couponId = UUID.randomUUID()
        val command = SaveCouponCommand(
            couponId,
            code = "SUMMER20",
            discount = BigDecimal("10.00"),
            minBasketValue = BigDecimal("50.00"),
        )
        val expectedCoupon = Coupon(
            couponId,
            code = CouponCode(command.code),
            discount = command.discount,
            minBasketValue = command.minBasketValue,
        )
        every { repository.save(expectedCoupon) } returns expectedCoupon
        every { repository.findById(couponId) } returns null

        val saveCouponResult = useCase.execute(command)

        verify(exactly = 1) { repository.save(expectedCoupon) }
        assertEquals(SaveCouponResult.Created, saveCouponResult)
    }

    @Test
    fun `should save and update a coupon when command is valid`() {
        val couponId = UUID.randomUUID()
        val command = SaveCouponCommand(
            couponId,
            code = "SUMMER20",
            discount = BigDecimal("10.00"),
            minBasketValue = BigDecimal("50.00"),
        )
        val expectedCoupon = Coupon(
            couponId,
            code = CouponCode(command.code),
            discount = command.discount,
            minBasketValue = command.minBasketValue,
        )
        every { repository.save(expectedCoupon) } returns expectedCoupon
        every { repository.findById(couponId) } returns expectedCoupon

        val saveCouponResult = useCase.execute(command)

        verify(exactly = 1) { repository.save(expectedCoupon) }
        assertEquals(SaveCouponResult.Updated, saveCouponResult)
    }

    @Test
    fun `should propagate SaveCouponFailed when repository fails`() {
        val command = SaveCouponCommand(
            couponId = UUID.randomUUID(),
            code = "SUMMER20",
            discount = BigDecimal("10.00"),
            minBasketValue = BigDecimal("50.00"),
        )
        every { repository.findById(command.couponId) } returns null
        every { repository.save(any()) } throws SaveCouponFailed("DB error")

        assertThrows<SaveCouponFailed> { useCase.execute(command) }
    }

    @Test
    fun `should propagate CouponAlreadyExists when coupon code is duplicate`() {
        val command = SaveCouponCommand(
            couponId = UUID.randomUUID(),
            code = "SUMMER20",
            discount = BigDecimal("10.00"),
            minBasketValue = BigDecimal("50.00"),
        )
        every { repository.findById(command.couponId) } returns null
        every { repository.save(any()) } throws CouponAlreadyExists(command.code)

        assertThrows<CouponAlreadyExists> { useCase.execute(command) }
    }
}
