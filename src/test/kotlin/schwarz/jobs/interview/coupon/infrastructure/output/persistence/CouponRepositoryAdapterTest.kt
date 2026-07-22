package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

@SpringBootTest
@Transactional
class CouponRepositoryAdapterTest {

    @Autowired
    private lateinit var couponRepositoryAdapter: CouponRepositoryAdapter

    @Test
    fun `Should find coupon by code through output adapter`() {
        val coupon = couponRepositoryAdapter.findByCode("TEST1")

        Assertions.assertTrue(coupon.isPresent)
        Assertions.assertEquals("TEST1", coupon.get().code)
        Assertions.assertEquals(BigDecimal("10.00"), coupon.get().discount)
    }

    @Test
    fun `Should find coupons by codes through output adapter`() {
        val coupons = couponRepositoryAdapter.findByCodes(listOf("TEST1", "TEST2"))

        Assertions.assertEquals(setOf("TEST1", "TEST2"), coupons.map { it.code }.toSet())
    }

    @Test
    fun `Should save coupon through output adapter`() {
        val coupon = Coupon(
            code = "SAVE1",
            discount = BigDecimal("5.00"),
            minBasketValue = BigDecimal("25.00"),
        )

        val savedCoupon = couponRepositoryAdapter.save(coupon)

        Assertions.assertNotNull(savedCoupon.id)
        Assertions.assertEquals("SAVE1", savedCoupon.code)
        Assertions.assertEquals(BigDecimal("5.00"), savedCoupon.discount)
    }
}
