package schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema
data class ErrorResponse(
    val status: Int,
    val message: String?,
)
