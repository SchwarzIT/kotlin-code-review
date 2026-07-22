package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

@SpringBootTest
@Transactional
class BasketRepositoryAdapterTest {

    @Autowired
    private lateinit var basketRepositoryAdapter: BasketRepositoryAdapter

    @Test
    fun `Should find basket by id through output adapter`() {
        val basket = basketRepositoryAdapter.findById(1)

        Assertions.assertTrue(basket.isPresent)
        Assertions.assertEquals(1, basket.get().id)
        Assertions.assertEquals(BigDecimal("100.00"), basket.get().value)
        Assertions.assertFalse(basket.get().applicationSuccessful)
    }

    @Test
    fun `Should save basket with applied coupon relation through output adapter`() {
        val coupon = Coupon(
            code = "TEST1",
            discount = BigDecimal("10.00"),
            minBasketValue = BigDecimal("50.00"),
        )
        val basket = Basket(
            id = 1,
            value = BigDecimal("100.00"),
            appliedDiscount = coupon.discount,
            applicationSuccessful = true,
            appliedCoupons = listOf(coupon),
        )

        val savedBasket = basketRepositoryAdapter.save(basket)

        Assertions.assertEquals(1, savedBasket.id)
        Assertions.assertTrue(savedBasket.applicationSuccessful)
        Assertions.assertEquals(BigDecimal("10.00"), savedBasket.appliedDiscount)
        Assertions.assertEquals(listOf("TEST1"), savedBasket.appliedCoupons.map { it.code })
    }
}
