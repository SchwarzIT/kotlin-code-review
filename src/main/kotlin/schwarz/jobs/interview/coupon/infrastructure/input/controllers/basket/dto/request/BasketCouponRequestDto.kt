package schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class BasketCouponRequestDto(
    @field:Schema(required = true)
    @field:NotBlank(message = "Coupon code must not be blank")
    @field:Size(max = 250, message = "Coupon code must have at most 250 characters")
    val code: String,
)
