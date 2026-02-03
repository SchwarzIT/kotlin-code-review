package schwarz.jobs.interview.coupon.infrastructure.controllers.error

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import schwarz.jobs.interview.coupon.domain.basket.exceptions.BasketNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.exceptions.CouponNotApplicableException
import schwarz.jobs.interview.coupon.domain.coupon.exceptions.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.shared.error.DomainRuleViolationException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BasketNotFoundException::class)
    fun handleBasketNotFound(ex: BasketNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(ex.message ?: "Basket not found"))

    @ExceptionHandler(CouponNotFoundException::class)
    fun handleCouponNotFound(ex: CouponNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(ex.message ?: "Coupon not found"))

    @ExceptionHandler(CouponNotApplicableException::class)
    fun handleCouponNotApplicable(ex: CouponNotApplicableException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "Coupon cannot be applied"))

    @ExceptionHandler(DomainRuleViolationException::class)
    fun handleDomainRuleViolation(ex: DomainRuleViolationException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(ex.message ?: "Invalid domain rule"))
}