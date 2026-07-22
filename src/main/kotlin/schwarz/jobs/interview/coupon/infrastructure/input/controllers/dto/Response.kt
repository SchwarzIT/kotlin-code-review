package schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto

import com.fasterxml.jackson.annotation.JsonPropertyOrder
import org.springframework.http.HttpStatus

@JsonPropertyOrder("status", "message", "data")
abstract class Response(
    val status: Int,
    val message: String,
    open val data: Any?,
) {
    constructor(message: String, data: Any?) : this(HttpStatus.OK.value(), message, data)
}
