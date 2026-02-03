package schwarz.jobs.interview.coupon.infrastructure.controllers.coupon

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto.CouponDto

@Component
class CouponDtoMapper {

    fun toDto(coupon: Coupon): CouponDto =
        CouponDto(
            code = coupon.code.value,
            discount = coupon.discount,
            minBasketValue = coupon.minBasketValue.amount
        )
}