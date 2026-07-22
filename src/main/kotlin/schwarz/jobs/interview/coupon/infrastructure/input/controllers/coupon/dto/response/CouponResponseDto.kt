package schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon.dto.response

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

data class CouponResponseDto(
    val discount: BigDecimal,
    val code: String,
    val minBasketValue: BigDecimal,
) {
    companion object {
        fun fromDomain(coupon: Coupon): CouponResponseDto {
            return CouponResponseDto(
                code = coupon.code,
                discount = coupon.discount,
                minBasketValue = coupon.minBasketValue,
            )
        }
    }
}
