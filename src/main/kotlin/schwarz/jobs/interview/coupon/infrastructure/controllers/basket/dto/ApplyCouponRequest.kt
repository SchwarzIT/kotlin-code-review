package schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto

import jakarta.validation.constraints.NotBlank

data class ApplyCouponRequest(
    @field:NotBlank(message = "Coupon code is required")
    val couponCode: String
)
