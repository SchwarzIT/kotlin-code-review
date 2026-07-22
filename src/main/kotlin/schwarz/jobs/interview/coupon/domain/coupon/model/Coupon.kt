package schwarz.jobs.interview.coupon.domain.coupon.model

import java.math.BigDecimal

data class Coupon(
    val id: Long? = null,
    val code: String,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)