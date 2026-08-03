package schwarz.jobs.interview.coupon.infrastructure.helper.repositories

import org.springframework.jdbc.core.JdbcTemplate
import java.math.BigDecimal

class CouponRepositoryForTest(private val jdbcTemplate: JdbcTemplate) {

    fun add(id: String, code: String, discount: BigDecimal, minBasketValue: BigDecimal) {
        jdbcTemplate.update(
            """
                INSERT INTO coupon (id, code, discount, min_basket_value)
                VALUES (?, ?, ?, ?)
            """,
            id,
            code,
            discount,
            minBasketValue,
        )
    }

    fun exists(id: String, code: String, discount: BigDecimal, minBasketValue: BigDecimal): Boolean =
        jdbcTemplate.queryForObject(
            """
                SELECT COUNT(*)
                FROM coupon
                WHERE id = ?
                AND code = ?
                AND discount = ?
                AND min_basket_value = ?
            """,
            Int::class.java,
            id,
            code,
            discount,
            minBasketValue,
        )!! > 0
}
