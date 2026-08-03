package schwarz.jobs.interview.coupon.infrastructure.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import schwarz.jobs.interview.coupon.application.ApplyCouponCommand
import schwarz.jobs.interview.coupon.application.ApplyCouponUseCase
import schwarz.jobs.interview.coupon.domain.coupon.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.NegativeDiscountOnBasketValueException
import java.math.BigDecimal

@RestController
class PostApplyCouponController(private val applyCouponUseCase: ApplyCouponUseCase) {
    @PostMapping("/api/coupon/{couponCode}/apply")
    fun postApplyCoupon(
        @PathVariable couponCode: String,
        @RequestBody postApplyCouponRequestBody: PostApplyCouponRequestBody
    ): ResponseEntity<Any>? {
        val applyCouponCommand = ApplyCouponCommand(
            couponCode,
            postApplyCouponRequestBody.basketValue,
            postApplyCouponRequestBody.appliedDiscount,
            postApplyCouponRequestBody.applicationSuccessful
        )
        return try {
            val basket = applyCouponUseCase.execute(applyCouponCommand)
            ResponseEntity.ok(basket)
        } catch (_: CouponNotFoundException) {
            ResponseEntity.notFound().build()
        } catch (e: NegativeDiscountOnBasketValueException) {
            ResponseEntity.status(HttpStatus.CONFLICT).body(e.message)
        }
    }
}

data class PostApplyCouponRequestBody(
    val basketValue: BigDecimal,
    val appliedDiscount: BigDecimal,
    val applicationSuccessful: Boolean,
)