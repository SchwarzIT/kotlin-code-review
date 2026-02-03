package schwarz.jobs.interview.coupon.domain.coupon.ports

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode

interface ForFindingCoupons {
    fun findByCode(aCode: CouponCode): Coupon?
    fun findByCodes(codes: List<CouponCode>): List<Coupon>
}
