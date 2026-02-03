package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import java.math.BigDecimal

@DataJpaTest
@Import(H2ForFindingCoupons::class, H2CouponMapper::class)
class H2ForFindingCouponsTest {

    @Autowired
    lateinit var adapter: H2ForFindingCoupons

    @Autowired
    lateinit var repository: CouponRepository

    @Test
    fun `should findByCode when coupon exists`() {
        // Given
        val entity = CouponEntity(
            id = null,
            code = "FOUND",
            discount = BigDecimal.TEN,
            minBasketValue = BigDecimal.ZERO
        )
        val savedEntity = repository.save(entity)

        // When
        val result = adapter.findByCode(CouponCode("FOUND"))

        // Then
        assertEquals(savedEntity.id!!, result?.id?.value)
        assertEquals("FOUND", result?.code?.value)
    }

    @Test
    fun `should findByCode return null when coupon does not exist`() {
        // Given - Empty DB

        // When
        val result = adapter.findByCode(CouponCode("GHOST"))

        // Then
        assertNull(result)
    }

    @Test
    fun `should findByCodes when multiple coupons exist`() {
        // Given
        repository.save(CouponEntity(id = null, code = "A", discount = BigDecimal.ONE, minBasketValue = BigDecimal.ZERO))
        repository.save(CouponEntity(id = null, code = "B", discount = BigDecimal.ONE, minBasketValue = BigDecimal.ZERO))
        repository.save(CouponEntity(id = null, code = "C", discount = BigDecimal.ONE, minBasketValue = BigDecimal.ZERO))

        val codesToFind = listOf(CouponCode("A"), CouponCode("C"))

        // When
        val results = adapter.findByCodes(codesToFind)

        // Then
        assertEquals(2, results.size)
        val foundCodes = results.map { it.code.value }
        assertEquals(listOf("A", "C"), foundCodes.sorted())
    }
}