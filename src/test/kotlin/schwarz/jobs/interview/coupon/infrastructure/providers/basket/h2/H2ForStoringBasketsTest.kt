package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import schwarz.jobs.interview.coupon.domain.basket.model.AppliedCoupon
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal
import java.time.Instant

@DataJpaTest
@Import(H2ForStoringBaskets::class, H2BasketMapper::class)
class H2ForStoringBasketsTest {

    @Autowired
    lateinit var adapter: H2ForStoringBaskets

    @Autowired
    lateinit var repository: BasketRepository

    @Test
    fun `should save basket and cascade applied coupons`() {
        // Given
        val appliedCoupon = AppliedCoupon(
            id = CouponId(99L),
            code = CouponCode("PROMOTION"),
            discountAmount = Money(BigDecimal("10.00")),
            appliedAt = Instant.now()
        )

        val newBasket = Basket(
            id = null,
            amount = Money(BigDecimal("100.00")),
            appliedCoupons = listOf(appliedCoupon)
        )

        // When
        val savedBasket = adapter.save(newBasket)

        // Then
        assertNotNull(savedBasket.id)

        val entityInDb = repository.findById(savedBasket.id!!.value).orElseThrow()
        assertEquals(BigDecimal("100.00"), entityInDb.amount)
        assertEquals(1, entityInDb.appliedCoupons.size)
        assertEquals("PROMOTION", entityInDb.appliedCoupons[0].couponCode)
    }
}