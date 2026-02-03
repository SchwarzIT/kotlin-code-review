package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money

@Component
class H2CouponMapper {
    fun toDomain(entity: CouponEntity): Coupon =
        Coupon(
            id = entity.id?.let { CouponId(it) },
            code = CouponCode(entity.code),
            discount = entity.discount,
            minBasketValue = Money(entity.minBasketValue)
        )

    fun toEntity(model: Coupon): CouponEntity =
        CouponEntity(
            id = model.id?.value,
            code = model.code.value,
            discount = model.discount,
            minBasketValue = model.minBasketValue.amount
        )
}