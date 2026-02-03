package schwarz.jobs.interview.coupon.domain.coupon.ports

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon

interface ForStoringCoupons {

    fun store(aCoupon: Coupon): Coupon
}
