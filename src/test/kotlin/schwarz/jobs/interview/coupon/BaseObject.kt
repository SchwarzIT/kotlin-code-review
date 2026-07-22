package schwarz.jobs.interview.coupon

import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

object BaseObject {

    val baseCoupon = Coupon(
        id = 100,
        code = "coupon1",
        discount = BigDecimal("1.0"),
        minBasketValue = BigDecimal("50.0")
    )

    val baseBasket = Basket(
        id = 1,
        value = BigDecimal("100.0"),
        appliedDiscount = BigDecimal.ZERO,
        applicationSuccessful = false,
    )
}
