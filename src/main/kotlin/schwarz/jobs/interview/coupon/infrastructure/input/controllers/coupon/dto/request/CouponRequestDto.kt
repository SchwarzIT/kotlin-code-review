package schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

data class CouponRequestDto(
    @field:NotBlank(message = "Coupon code must not be blank")
    @field:Size(max = 250, message = "Coupon code must have at most 250 characters")
    val code: String,

    @field:Positive(message = "Discount must be a positive number")
    val discount: BigDecimal,

    @field:Positive(message = "Minimum basket value must be a positive number")
    val minBasketValue: BigDecimal,
) {

    fun toDomain(): Coupon {
        return Coupon(
            code = code,
            discount = discount,
            minBasketValue = minBasketValue,
        )
    }
}
