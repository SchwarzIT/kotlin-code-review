package schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Positive
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import schwarz.jobs.interview.coupon.application.basket.service.BasketService
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket.dto.request.BasketCouponRequestDto
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket.dto.response.BasketResponseDto
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.ErrorResponse
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.GenericResponse
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.Response

@Validated
@RestController
@Tag(name = "Baskets", description = "Operations to apply coupons to baskets")
@RequestMapping("/api/v1/baskets")
class BasketResource(
    private val basketService: BasketService,
) {

    @Operation(
        summary = "Apply coupon",
        description = "Applies a coupon to a basket when the coupon rules are met.",
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Coupon applied successfully",
                content = [Content(schema = Schema(implementation = GenericResponse::class))],
            ),
            ApiResponse(responseCode = "400", description = "Invalid basket id, coupon code or coupon rules",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "404", description = "Basket or coupon not found",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "409", description = "Coupon already applied to basket",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "500", description = "Unexpected error",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
        ],
    )
    @PostMapping("/{basketId}/coupons")
    fun applyCoupon(
        @Parameter(description = "Basket id where the coupon will be applied", required = true, example = "1",)
        @PathVariable @Positive(message = "Basket id must be a positive number") basketId: Long,
        @Parameter(description ="Coupon code to apply to the basket")
        @RequestBody @Valid basketCouponRequestDto: BasketCouponRequestDto,
    ): ResponseEntity<Response> {
        val basket = basketService.applyCoupon(
            basketId,
            basketCouponRequestDto.code,
        )
        val response: Response = GenericResponse(
            "Coupon applied successfully to basket $basketId",
            BasketResponseDto.fromDomain(basket),
        )

        return ResponseEntity.ok(response)
    }
}
