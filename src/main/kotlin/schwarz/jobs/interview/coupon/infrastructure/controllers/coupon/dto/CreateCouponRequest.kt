package schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto

import java.math.BigDecimal

data class CreateCouponRequest(
    val code: String,

    val discount: BigDecimal,

    val minBasketValue: BigDecimal
)
