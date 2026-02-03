package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2


import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

@DataJpaTest
@Import(H2ForStoringCoupons::class, H2CouponMapper::class)
class H2ForStoringCouponsTest {

    @Autowired
    lateinit var adapter: H2ForStoringCoupons

    @Autowired
    lateinit var repository: CouponRepository

    @Test
    fun `should store coupon when data is valid`() {
        // Given
        val newCoupon = Coupon(
            id = null,
            code = CouponCode("SAVE50"),
            discount = BigDecimal("50.00"),
            minBasketValue = Money(BigDecimal("100.00"))
        )

        // When
        val savedCoupon = adapter.store(newCoupon)

        // Then
        assertNotNull(savedCoupon.id)
        assertEquals(newCoupon.code, savedCoupon.code)

        val entityInDb = repository.findById(savedCoupon.id.value).orElseThrow()
        assertEquals("SAVE50", entityInDb.code)
    }
}