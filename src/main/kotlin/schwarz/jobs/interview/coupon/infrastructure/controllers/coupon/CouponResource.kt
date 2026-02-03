package schwarz.jobs.interview.coupon.infrastructure.controllers.coupon

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.ArraySchema
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import schwarz.jobs.interview.coupon.application.coupon.CouponService
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto.CouponDto
import schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto.CreateCouponRequest
import java.net.URI

@RestController
@RequestMapping("/api/v2/coupons")
@Tag(
    name = "Coupons",
    description = "Operations for creating and retrieving discount coupons"
)
class CouponResource(
    private val couponService: CouponService,
    private val couponMapper: CouponDtoMapper
) {

    @Operation(
        summary = "Create a new coupon",
        description = "Creates a new discount coupon with a unique code, discount amount, and minimum basket value condition."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "201",
                description = "Coupon successfully created.",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = CouponDto::class))]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Bad Request. Validation error (e.g. empty code, negative discount) or domain rule violation.",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ErrorResponse::class)
                )]
            ),
            ApiResponse(
                responseCode = "409",
                description = "Conflict. A coupon with the same code already exists.",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = ErrorResponse::class)
                )]
            )
        ]
    )
    @PostMapping("/create")
    fun create(@RequestBody @Valid request: CreateCouponRequest): ResponseEntity<CouponDto> {
        val coupon = couponService.createCoupon(
            CouponCode(request.code),
            request.discount,
            Money(request.minBasketValue)
        )
        val responseDto = couponMapper.toDto(coupon)

        return ResponseEntity
            .created(URI.create("/coupons/${coupon.code.value}"))
            .body(responseDto)
    }

    @Operation(
        summary = "Retrieve coupons by code",
        description = "Fetches a list of coupons based on the provided list of codes. Unknown codes are ignored."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "List of coupons retrieved successfully.",
                content = [Content(
                    mediaType = "application/json",
                    array = ArraySchema(schema = Schema(implementation = CouponDto::class))
                )]
            )
        ]
    )
    @GetMapping
    fun getCoupons(@RequestParam codes: List<String>): List<CouponDto> {
        val couponCodes = codes.map { CouponCode(it) }
        return couponService.getCoupons(couponCodes)
            .map { couponMapper.toDto(it) }
    }
}