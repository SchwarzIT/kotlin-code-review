package schwarz.jobs.interview.coupon.domain.coupon.exception

import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException

class CouponAlreadyExistsException(code: String) : ResourceAlreadyExistsException("Coupon already exists with code: $code")
