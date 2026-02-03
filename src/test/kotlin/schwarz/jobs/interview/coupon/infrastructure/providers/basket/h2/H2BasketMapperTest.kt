package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.domain.basket.model.AppliedCoupon
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal
import java.time.Instant

class H2BasketMapperTest {

    private val mapper = H2BasketMapper()

    private val now = Instant.now()

    @Test
    fun `should map toEntity ensuring parent-child relationship`() {
        // Given
        val domainCoupon = AppliedCoupon(
            id = CouponId(11L),
            code = CouponCode("PROMO"),
            discountAmount = Money(BigDecimal("10.00")),
            appliedAt = now
        )
        val domainBasket = Basket(
            id = BasketId(21L),
            amount = Money(BigDecimal("100.00")),
            appliedCoupons = listOf(domainCoupon)
        )

        // When
        val entity = mapper.toEntity(domainBasket)

        // Then
        assertEquals(21L, entity.id)
        assertEquals(BigDecimal("100.00"), entity.amount)
        assertEquals(1, entity.appliedCoupons.size)

        val mappedCoupon = entity.appliedCoupons[0]
        assertEquals(11L, mappedCoupon.couponId)
        assertEquals("PROMO", mappedCoupon.couponCode)
        assertEquals(entity, mappedCoupon.basket)
    }

    @Test
    fun `should map toDomain including applied coupons`() {
        // Given
        val basketEntity = BasketEntity(
            id = 11L,
            amount = BigDecimal("200.00"),
            totalDiscount = BigDecimal("20.00"),
            appliedCoupons = mutableListOf()
        )
        val couponEntity = BasketCouponEntity(
            id = 1L,
            basket = basketEntity,
            couponId = 21L,
            couponCode = "DISCOUNT",
            discountAmount = BigDecimal("20.00"),
            appliedAt = now
        )
        basketEntity.appliedCoupons.add(couponEntity)

        // When
        val domain = mapper.toDomain(basketEntity)

        // Then
        assertEquals(11L, domain.id?.value)
        assertEquals(1, domain.appliedCoupons.size)

        with(domain.appliedCoupons[0]) {
            assertEquals(21L, id.value)
            assertEquals("DISCOUNT", code.value)
            assertEquals(BigDecimal("20.00"), discountAmount.amount)
            assertEquals(now, appliedAt)
        }
    }
}