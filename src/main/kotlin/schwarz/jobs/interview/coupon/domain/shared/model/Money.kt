package schwarz.jobs.interview.coupon.domain.shared.model

import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException
import java.math.BigDecimal

data class Money(val amount: BigDecimal) {
    init {
        if (amount.scale() > 2) {
            throw DomainRuleViolationException("Money can have at most 2 decimal places")
        }
    }

    operator fun plus(other: Money) = Money(amount + other.amount)
    operator fun minus(other: Money) = Money(amount - other.amount)
    operator fun times(multiplier: BigDecimal) = Money(amount * multiplier)
    operator fun compareTo(other: Money) = amount.compareTo(other.amount)

    fun isPositive() = amount > BigDecimal.ZERO

    companion object {
        val ZERO = Money(BigDecimal.ZERO)
    }
}