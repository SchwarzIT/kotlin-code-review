package schwarz.jobs.interview.coupon.domain.basket.model

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

data class Basket(
    val id: BasketId? = null,
    val amount: Money,
    val appliedCoupons: List<AppliedCoupon> = emptyList()
) {
    val totalDiscount: Money
        get() = appliedCoupons.fold(Money.ZERO) { acc, coupon ->
            acc + coupon.discountAmount
        }

    val finalAmount: Money
        get() = amount - totalDiscount

    fun hasCoupon(couponId: CouponId): Boolean =
        appliedCoupons.any { it.id == couponId }

    fun applyCoupon(coupon: Coupon): Basket {
        require(coupon.id != null) { "Coupon must have an ID" }
        require(!hasCoupon(coupon.id)) { "Coupon already applied" }
        require(amount.isPositive()) {
            "Cannot apply coupon to basket with non-positive amount"
        }
        require(amount >= coupon.minBasketValue) {
            "Basket amount $amount is below minimum required ${coupon.minBasketValue}"
        }
        val discountAmount = calculateDiscount(amount, coupon.discount)
        return copy(
            appliedCoupons = appliedCoupons + AppliedCoupon(
                id = coupon.id,
                code = coupon.code,
                discountAmount = discountAmount
            )
        )
    }

    private fun calculateDiscount(amount: Money, percentage: BigDecimal): Money {
        val discountDecimal = percentage.divide(BigDecimal(100))
        val absolutDiscount = amount.amount * discountDecimal
        return Money(absolutDiscount.setScale(2))
    }
}