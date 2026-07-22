package schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import schwarz.jobs.interview.coupon.application.coupon.service.CouponService
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon.dto.request.CouponRequestDto
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon.dto.response.CouponResponseDto
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.ErrorResponse
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.GenericResponse
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.Response

@Validated
@RestController
@Tag(name = "Coupons", description = "Operations to create and retrieve coupons")
@RequestMapping("/api/v1/coupons")
class CouponResource(
    private val couponService: CouponService,
) {

    @Operation(
        summary = "Create coupon",
        description = "Creates a coupon with its code, discount and minimum basket value.",
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Coupon created successfully",
                content = [Content(schema = Schema(implementation = GenericResponse::class))],
            ),
            ApiResponse(responseCode = "400", description = "Invalid coupon data",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "409", description = "Coupon code already exists",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "500", description = "Unexpected error",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
        ],
    )
    @PostMapping
    fun create(
        @Parameter(description = "Coupon data to create")
        @RequestBody @Valid couponRequestDto: CouponRequestDto,
    ): ResponseEntity<Response> {
        val coupon = couponService.createCoupon(couponRequestDto.toDomain())
        val response: Response = GenericResponse(
            HttpStatus.CREATED.value(),
            "Coupon created successfully",
            CouponResponseDto.fromDomain(coupon),
        )

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response)
    }

    @Operation(summary = "Get coupons", description = "Returns the coupons matching the provided coupon codes.")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Coupons found successfully",
                content = [Content(schema = Schema(implementation = GenericResponse::class))],
            ),
            ApiResponse(responseCode = "400", description = "Invalid or missing coupon codes",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
            ApiResponse(responseCode = "500", description = "Unexpected error",
                content = [Content(schema = Schema(implementation = ErrorResponse::class))],
            ),
        ],
    )
    @GetMapping
    fun getCoupons(
        @Parameter(description = "Coupon codes to retrieve. Provide at least one value.",
            required = true, example = "SUMMER10"
        ) @RequestParam @NotEmpty(message = "At least one coupon code must be provided")
        codes: List<@NotBlank(message = "Coupon code must not be blank") String>,
    ): ResponseEntity<Response> {
        val coupons = couponService.getCoupons(codes).map(CouponResponseDto.Companion::fromDomain)
        val response: Response = GenericResponse("Coupons found successfully", coupons)

        return ResponseEntity.ok(response)
    }
}
