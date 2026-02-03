package schwarz.jobs.interview.coupon.infrastructure.controllers.basket

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.basket.model.AppliedCoupon
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto.AppliedCouponDto
import schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto.BasketDto

@Component
class BasketDtoMapper {

    fun toDto(basket: Basket): BasketDto =
        BasketDto(
            id = basket.id?.value,
            amount = basket.amount.amount,
            totalDiscount = basket.totalDiscount.amount,
            finalAmount = basket.finalAmount.amount,
            appliedCoupons = basket.appliedCoupons.map { appliedCouponToDto(it) }
        )

    private fun appliedCouponToDto(appliedCoupon: AppliedCoupon): AppliedCouponDto =
        AppliedCouponDto(
            code = appliedCoupon.code.value,
            discountAmount = appliedCoupon.discountAmount.amount,
            appliedAt = appliedCoupon.appliedAt.toString()
        )
}