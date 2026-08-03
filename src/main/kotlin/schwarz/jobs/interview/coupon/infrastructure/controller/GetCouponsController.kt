package schwarz.jobs.interview.coupon.infrastructure.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import schwarz.jobs.interview.coupon.application.CouponDto
import schwarz.jobs.interview.coupon.application.FindCouponsQuery
import schwarz.jobs.interview.coupon.application.FindCouponsUseCase

@RestController
class GetCouponsController(private val findCouponsUseCase: FindCouponsUseCase) {
    @GetMapping("/api/coupons")
    fun getCoupons(@RequestParam(required = false) codes: List<String>?): ResponseEntity<CouponResponse> {
        val coupons = findCouponsUseCase.execute(FindCouponsQuery(codes ?: emptyList()))
        return ResponseEntity.ok(CouponResponse(coupons))
    }
}

data class CouponResponse(val coupons: List<CouponDto>)
