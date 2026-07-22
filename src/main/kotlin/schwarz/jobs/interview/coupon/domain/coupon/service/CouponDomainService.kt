package schwarz.jobs.interview.coupon.domain.coupon.service

import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.coupon.exception.CouponAlreadyAppliedException
import schwarz.jobs.interview.coupon.domain.coupon.exception.InvalidCouponException
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

class CouponDomainService {

    fun validate(coupon: Coupon) {
        if (coupon.code.isBlank()) {
            throw InvalidCouponException("Coupon code must not be blank")
        }

        if (coupon.discount <= BigDecimal.ZERO) {
            throw InvalidCouponException("Discount must be a positive number")
        }

        if (coupon.minBasketValue <= BigDecimal.ZERO) {
            throw InvalidCouponException("Minimum basket value must be a positive number")
        }

        if (coupon.discount > coupon.minBasketValue) {
            throw InvalidCouponException("Discount must not be greater than minimum basket value")
        }
    }

    fun applyCoupon(basket: Basket, coupon: Coupon): Basket {
        validate(coupon)
        validateBasketCanUseCoupon(basket, coupon)

        basket.applyCoupon(coupon)
        return basket
    }

    private fun validateBasketCanUseCoupon(basket: Basket, coupon: Coupon) {
        if (basket.applicationSuccessful) {
            throw CouponAlreadyAppliedException()
        }

        if (basket.value < BigDecimal.ZERO) {
            throw InvalidCouponException("Can't apply coupons to a basket with negative value")
        }

        if (basket.value < coupon.minBasketValue) {
            throw InvalidCouponException("Basket value must be greater than or equal to coupon minimum basket value")
        }
    }
}
