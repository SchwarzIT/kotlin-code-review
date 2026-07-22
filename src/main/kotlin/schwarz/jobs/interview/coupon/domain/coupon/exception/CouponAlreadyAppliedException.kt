package schwarz.jobs.interview.coupon.domain.coupon.exception

import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException

class CouponAlreadyAppliedException : ResourceAlreadyExistsException("Coupon already applied to basket")
