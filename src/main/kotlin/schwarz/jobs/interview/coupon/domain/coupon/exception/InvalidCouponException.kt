package schwarz.jobs.interview.coupon.domain.coupon.exception

import schwarz.jobs.interview.coupon.domain.exception.BadRequestException

class InvalidCouponException(message: String) : BadRequestException(message)
