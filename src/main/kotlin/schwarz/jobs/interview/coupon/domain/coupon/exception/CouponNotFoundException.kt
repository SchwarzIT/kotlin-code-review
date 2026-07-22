package schwarz.jobs.interview.coupon.domain.coupon.exception

import schwarz.jobs.interview.coupon.domain.exception.ResourceNotFoundException

class CouponNotFoundException(code: String) : ResourceNotFoundException("Coupon not found with code: $code")
