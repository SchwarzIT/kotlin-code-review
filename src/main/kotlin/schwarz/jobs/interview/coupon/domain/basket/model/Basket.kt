package schwarz.jobs.interview.coupon.domain.basket.model

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

data class Basket(
    val id: Long? = null,
    var value: BigDecimal,
    var appliedDiscount: BigDecimal = BigDecimal.ZERO,
    var applicationSuccessful: Boolean = false,
    var appliedCoupons: List<Coupon> = emptyList(),
) {
    fun applyCoupon(coupon: Coupon) {
        this.applicationSuccessful = true
        this.appliedDiscount = coupon.discount
        this.appliedCoupons = appliedCoupons + coupon
    }
}
