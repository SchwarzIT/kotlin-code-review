package schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto

import jakarta.validation.constraints.NotBlank
import java.math.BigDecimal

data class CouponDto(

    @field:NotBlank(message = "Coupon code is required")
    val code: String,

    @field:NotBlank(message = "Coupon code is required")
    val discount: BigDecimal,

    @field:NotBlank(message = "Coupon code is required")
    val minBasketValue: BigDecimal,
)
