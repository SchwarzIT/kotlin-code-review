package schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto

import java.math.BigDecimal

data class BasketDto(
    val id: Long?,
    val amount: BigDecimal,
    val totalDiscount: BigDecimal,
    val finalAmount: BigDecimal,
    val appliedCoupons: List<AppliedCouponDto>
)
