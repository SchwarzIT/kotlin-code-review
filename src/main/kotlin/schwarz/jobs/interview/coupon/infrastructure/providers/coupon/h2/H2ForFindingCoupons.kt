package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForFindingCoupons

@Component
class H2ForFindingCoupons(
    private val couponRepository: CouponRepository,
    private val mapper: H2CouponMapper
) : ForFindingCoupons {

    override fun findByCode(aCode: CouponCode): Coupon? =
        couponRepository.findByCode(aCode.value)?.let {
            mapper.toDomain(it)
        }

    override fun findByCodes(codes: List<CouponCode>): List<Coupon> {
        val codeValues = codes.map { it.value }
        return couponRepository.findByCodeIn(codeValues)
            .map { mapper.toDomain(it) }
    }
}
