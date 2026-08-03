package schwarz.jobs.interview.coupon.domain.basket

import java.math.BigDecimal

data class Basket(
    var value: BigDecimal,
    var appliedDiscount: BigDecimal,
    var applicationSuccessful: Boolean,
) {
    fun applyDiscount(discount: BigDecimal) {
        if (value.toDouble() < 0.0) throw NegativeDiscountOnBasketValueException()

        if (value.toDouble() == 0.0) return

        this.applicationSuccessful = false
        this.appliedDiscount = discount
    }
}