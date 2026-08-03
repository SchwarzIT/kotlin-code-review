package schwarz.jobs.interview.coupon.domain.coupon

import java.math.BigDecimal
import java.util.UUID

data class Coupon(
    val couponId: UUID,
    val code: CouponCode,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)
