package schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto

import java.math.BigDecimal

data class AppliedCouponDto(
    val code: String,
    val discountAmount: BigDecimal,
    val appliedAt: String
)
