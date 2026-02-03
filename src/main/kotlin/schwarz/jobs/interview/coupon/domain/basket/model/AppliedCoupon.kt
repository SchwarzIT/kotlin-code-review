package schwarz.jobs.interview.coupon.domain.basket.model

import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.time.Instant

// NOTE: It can be enriched with more data if the domain requires to
// ie: isSuccessful, failureReason
data class AppliedCoupon(
    val id: CouponId,
    val code: CouponCode,
    val discountAmount: Money,
    val appliedAt: Instant = Instant.now()
)