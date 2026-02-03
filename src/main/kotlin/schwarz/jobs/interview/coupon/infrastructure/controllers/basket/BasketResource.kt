package schwarz.jobs.interview.coupon.infrastructure.controllers.basket

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import schwarz.jobs.interview.coupon.application.basket.BasketService
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto.ApplyCouponRequest
import schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto.BasketDto
import schwarz.jobs.interview.coupon.infrastructure.controllers.error.ErrorResponse

@RestController
@RequestMapping("/api/v2/baskets")
@Tag(
    name = "Basket",
    description = "Operations related to shopping baskets and discount calculations"
)
class BasketController(
    private val basketService: BasketService,
    private val basketMapper: BasketDtoMapper
) {

    @Operation(
        summary = "Apply a coupon to a basket",
        description = "Applies a specific coupon code to an existing basket. Recalculates the total amount and returns the updated basket state."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Coupon successfully applied. Returns the updated basket.",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = BasketDto::class))]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Bad Request. The coupon exists but cannot be applied (e.g. minimum basket value not reached) or the code format is invalid.",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = ErrorResponse::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Not Found. The basket ID or the coupon code does not exist.",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = ErrorResponse::class))]
            )
        ]
    )
    @PostMapping("/{basketId}/coupons")
    fun applyCoupon(
        @PathVariable basketId: Long,
        @RequestBody @Valid request: ApplyCouponRequest
    ): ResponseEntity<BasketDto> {

        val basket = basketService.applyCoupon(BasketId(basketId), CouponCode(request.couponCode))

        return ResponseEntity.ok(basketMapper.toDto(basket))
    }
}