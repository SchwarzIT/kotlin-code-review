package schwarz.jobs.interview.coupon.domain.coupon.model

import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

/*
    Aggregate root representing a Coupon
 */
data class Coupon(
    val id: CouponId? = null,
    val code: CouponCode,
    val discount: BigDecimal, // Assumed as a %, if it needs both options, % and absolute, it can be refactored to use the proper value object
    val minBasketValue: Money
) {
    init {
        if (discount <= BigDecimal.ZERO || discount > BigDecimal(100)) {
            throw DomainRuleViolationException("Discount must be between 0 and 100")
        }
        if (minBasketValue.amount < BigDecimal.ZERO) {
            throw DomainRuleViolationException("Min basket value must be at least 0")
        }
    }
}