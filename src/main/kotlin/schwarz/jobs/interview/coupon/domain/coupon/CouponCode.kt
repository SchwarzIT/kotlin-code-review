package schwarz.jobs.interview.coupon.domain.coupon

@JvmInline
value class CouponCode(val value: String) {
    init {
        require(value.isNotBlank()) { "Coupon code must not be blank" }
    }
}
