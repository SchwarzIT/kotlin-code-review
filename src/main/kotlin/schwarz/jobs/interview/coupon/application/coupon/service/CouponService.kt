package schwarz.jobs.interview.coupon.application.coupon.service

import org.springframework.stereotype.Service
import schwarz.jobs.interview.coupon.application.coupon.port.output.CouponRepositoryPort
import schwarz.jobs.interview.coupon.domain.coupon.exception.CouponAlreadyExistsException
import schwarz.jobs.interview.coupon.domain.coupon.exception.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.service.CouponDomainService

@Service
class CouponService(
    private val couponRepositoryPort: CouponRepositoryPort,
) {
    private val couponDomainService = CouponDomainService()

    fun getCoupon(code: String): Coupon {
        return couponRepositoryPort.findByCode(code).orElseThrow { CouponNotFoundException(code) }
    }

    fun getCoupons(codes: Collection<String>): List<Coupon> {
        return couponRepositoryPort.findByCodes(codes)
    }

    fun createCoupon(coupon: Coupon): Coupon {
        couponDomainService.validate(coupon)
        if (couponRepositoryPort.existsByCode(coupon.code)) {
            throw CouponAlreadyExistsException(coupon.code)
        }

        return couponRepositoryPort.save(coupon)
    }
}
