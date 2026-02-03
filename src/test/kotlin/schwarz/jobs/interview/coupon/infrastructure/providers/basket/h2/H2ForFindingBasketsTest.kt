package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import java.math.BigDecimal
import java.time.Instant

@DataJpaTest
@Import(H2ForFindingBaskets::class, H2BasketMapper::class)
class H2ForFindingBasketsTest {

    @Autowired
    lateinit var adapter: H2ForFindingBaskets

    @Autowired
    lateinit var repository: BasketRepository

    @Test
    fun `should find basket by id including coupons`() {
        // Given
        val basketEntity = BasketEntity(
            id = null,
            amount = BigDecimal("50.00"),
            totalDiscount = BigDecimal("5.00"),
            appliedCoupons = mutableListOf()
        )
        val couponEntity = BasketCouponEntity(
            id = null,
            basket = basketEntity,
            couponId = 21L,
            couponCode = "WELCOME",
            discountAmount = BigDecimal("5.00"),
            appliedAt = Instant.now()
        )
        basketEntity.appliedCoupons.add(couponEntity)

        val savedEntity = repository.save(basketEntity)
        val generatedId = BasketId(savedEntity.id!!)

        // When
        val result = adapter.findById(generatedId)

        // Then
        assertNotNull(result)
        assertEquals(generatedId, result.id)
        assertEquals(1, result.appliedCoupons.size)
        assertEquals("WELCOME", result.appliedCoupons.first().code.value)
    }

    @Test
    fun `should return null when basket does not exist`() {
        // Given
        val nonExistentId = BasketId(987L)

        // When
        val result = adapter.findById(nonExistentId)

        // Then
        assertNull(result)
    }
}