package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForStoringCoupons

@Component
class H2ForStoringCoupons(
    private val couponRepository: CouponRepository,
    private val mapper: H2CouponMapper
) : ForStoringCoupons {

    override fun store(aCoupon: Coupon): Coupon =
        couponRepository.save(mapper.toEntity(aCoupon))
            .let { mapper.toDomain(it) }
}
