package schwarz.jobs.interview.coupon.infrastructure.repository

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponAlreadyExists
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.util.UUID

@Repository
class H2CouponRepository(
    private val jdbc: NamedParameterJdbcTemplate
) : CouponRepository {

    override fun findAll(): List<Coupon> =
        jdbc.query(
            """
                SELECT * 
                FROM coupon
            """,
            rowMapper()
        )

    override fun findById(id: UUID): Coupon? =
        jdbc.query(
            """
                SELECT * FROM coupon
                WHERE id = :id
            """,
            mapOf("id" to id),
            rowMapper()
        ).firstOrNull()

    override fun findByCode(code: CouponCode): Coupon? =
        jdbc.query(
            """
                SELECT * FROM coupon
                WHERE code = :code
            """,
            mapOf("code" to code.value),
            rowMapper()
        ).firstOrNull()

    override fun save(coupon: Coupon): Coupon {
        try {
            jdbc.update(
                """
                    MERGE INTO coupon (id, code, discount, min_basket_value)
                    KEY (id)
                    VALUES (:id, :code, :discount, :minBasketValue)
                """,
                mapOf(
                    "id" to coupon.couponId,
                    "code" to coupon.code.value,
                    "discount" to coupon.discount,
                    "minBasketValue" to coupon.minBasketValue,
                )
            )
        } catch (_: DataIntegrityViolationException) {
            throw CouponAlreadyExists(coupon.code.value)
        }
        return coupon
    }

    override fun findByCodes(codes: List<CouponCode>): List<Coupon> =
        jdbc.query(
            """
                SELECT * FROM coupon
                WHERE code IN (:codes)
            """,
            mapOf("codes" to codes.map { it.value }),
            rowMapper()
        )

    private fun rowMapper() = RowMapper<Coupon> { rs, _ ->
        Coupon(
            couponId = rs.getObject("id", UUID::class.java),
            code = CouponCode(rs.getString("code")),
            discount = rs.getBigDecimal("discount"),
            minBasketValue = rs.getBigDecimal("min_basket_value"),
        )
    }
}
