package schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket.dto.response

import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon.dto.response.CouponResponseDto
import java.math.BigDecimal

data class BasketResponseDto(
    val id: Long?,
    val value: BigDecimal,
    val appliedDiscount: BigDecimal,
    val applicationSuccessful: Boolean,
    val appliedCoupons: List<CouponResponseDto>,
) {
    companion object {
        fun fromDomain(basket: Basket): BasketResponseDto {
            return BasketResponseDto(
                id = basket.id,
                value = basket.value,
                appliedDiscount = basket.appliedDiscount,
                applicationSuccessful = basket.applicationSuccessful,
                appliedCoupons = basket.appliedCoupons.map(CouponResponseDto.Companion::fromDomain),
            )
        }
    }
}
