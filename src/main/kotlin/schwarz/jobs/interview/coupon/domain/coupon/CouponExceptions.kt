package schwarz.jobs.interview.coupon.domain.coupon

sealed class CouponException(message: String) : Throwable(message)

sealed class CouponSaveException(message: String) : CouponException(message)
class SaveCouponFailed(message: String) : CouponSaveException(message)
class CouponAlreadyExists(code: String) : CouponSaveException("Coupon code $code already exists")

sealed class CouponFindException(message: String) : CouponException(message)
class CouponNotFoundException(couponId: String = "") : CouponFindException("Coupon $couponId not found")

