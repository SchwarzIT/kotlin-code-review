package schwarz.jobs.interview.coupon.infrastructure.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import schwarz.jobs.interview.coupon.application.SaveCouponCommand
import schwarz.jobs.interview.coupon.application.SaveCouponResult
import schwarz.jobs.interview.coupon.application.SaveCouponUseCase
import schwarz.jobs.interview.coupon.domain.coupon.CouponAlreadyExists
import schwarz.jobs.interview.coupon.domain.coupon.CouponSaveException
import schwarz.jobs.interview.coupon.domain.coupon.SaveCouponFailed
import java.math.BigDecimal
import java.util.UUID

@RestController
class PutCouponController(
    private val saveCouponUseCase: SaveCouponUseCase
) {
    @PutMapping("/api/coupons/{couponId}")
    fun createCoupon(
        @PathVariable couponId: UUID,
        @RequestBody body: CouponRequest,
    ): ResponseEntity<Any> {
        return try {
            val result = saveCouponUseCase.execute(SaveCouponCommand(
                couponId,
                body.code,
                body.discount,
                body.minBasketValue
            ))
            when (result) {
                is SaveCouponResult.Created -> ResponseEntity.status(HttpStatus.CREATED).build()
                is SaveCouponResult.Updated -> ResponseEntity.ok().build()
            }
        } catch (e: CouponSaveException) {
            when (e) {
                is CouponAlreadyExists -> ResponseEntity.status(HttpStatus.CONFLICT).body(e.message)
                is SaveCouponFailed -> ResponseEntity.internalServerError().build()
            }
        }
    }
}

data class CouponRequest(
    val code: String,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)
