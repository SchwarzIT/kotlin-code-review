package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

class H2CouponMapperTest {

    private val mapper = H2CouponMapper()

    @Test
    fun `should map toDomain when entity is valid`() {
        // Given
        val entity = CouponEntity(
            id = 123L,
            code = "PROMO20",
            discount = BigDecimal("20.00"),
            minBasketValue = BigDecimal("50.00")
        )

        // When
        val domain = mapper.toDomain(entity)

        // Then
        assertEquals(123L, domain.id?.value)
        assertEquals("PROMO20", domain.code.value)
        assertEquals(BigDecimal("20.00"), domain.discount)
        assertEquals(BigDecimal("50.00"), domain.minBasketValue.amount)
    }

    @Test
    fun `should map toDomain when id is null`() {
        // Given
        val entity = CouponEntity(
            id = null,
            code = "NEW",
            discount = BigDecimal.TEN,
            minBasketValue = BigDecimal.ZERO
        )

        // When
        val domain = mapper.toDomain(entity)

        // Then
        assertNull(domain.id)
        assertEquals("NEW", domain.code.value)
    }

    @Test
    fun `should map toEntity when domain is valid`() {
        // Given
        val domain = Coupon(
            id = CouponId(123L),
            code = CouponCode("PROMO20"),
            discount = BigDecimal("20.00"),
            minBasketValue = Money(BigDecimal("50.00"))
        )

        // When
        val entity = mapper.toEntity(domain)

        // Then
        assertEquals(123L, entity.id)
        assertEquals("PROMO20", entity.code)
        assertEquals(BigDecimal("20.00"), entity.discount)
        assertEquals(BigDecimal("50.00"), entity.minBasketValue)
    }
}