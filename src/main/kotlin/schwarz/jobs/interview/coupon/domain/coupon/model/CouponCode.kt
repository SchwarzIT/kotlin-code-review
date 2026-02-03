package schwarz.jobs.interview.coupon.domain.coupon.model

import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException

data class CouponCode(val value: String) {
    init {
        if (value.isBlank()) {
            throw DomainRuleViolationException("Coupon code cannot be empty")
        }
    }
}
