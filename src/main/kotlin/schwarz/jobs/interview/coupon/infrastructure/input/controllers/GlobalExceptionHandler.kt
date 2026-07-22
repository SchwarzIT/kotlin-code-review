package schwarz.jobs.interview.coupon.infrastructure.input.controllers

import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import schwarz.jobs.interview.coupon.domain.exception.ResourceAlreadyExistsException
import schwarz.jobs.interview.coupon.domain.exception.BadRequestException
import schwarz.jobs.interview.coupon.domain.exception.ResourceNotFoundException
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto.ErrorResponse

@RestControllerAdvice
class GlobalExceptionHandler {

    private val INVALID_REQUEST = "Invalid request"

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(exception: ResourceNotFoundException): ResponseEntity<ErrorResponse> {
        return errorResponse(HttpStatus.NOT_FOUND, exception.message)
    }

    @ExceptionHandler(ResourceAlreadyExistsException::class)
    fun handleAlreadyExists(exception: ResourceAlreadyExistsException): ResponseEntity<ErrorResponse> {
        return errorResponse(HttpStatus.CONFLICT, exception.message)
    }

    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(exception: BadRequestException): ResponseEntity<ErrorResponse> {
        return errorResponse(HttpStatus.BAD_REQUEST, exception.message)
    }

    @ExceptionHandler(
        MethodArgumentNotValidException::class,
        ConstraintViolationException::class,
        HandlerMethodValidationException::class,
        HttpMessageNotReadableException::class,
        MissingServletRequestParameterException::class,
    )
    fun handleRequestValidation(exception: Exception): ResponseEntity<ErrorResponse> {
        return errorResponse(HttpStatus.BAD_REQUEST, validationMessage(exception))
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(): ResponseEntity<ErrorResponse> {
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error")
    }

    private fun errorResponse(status: HttpStatus, message: String?): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(status).body(ErrorResponse(status.value(), message))
    }

    private fun validationMessage(exception: Exception): String {
        return when (exception) {
            is MethodArgumentNotValidException -> {
                exception.bindingResult.fieldErrors.joinToString("; ") {
                    "${it.field}: ${it.defaultMessage}"
                }.ifBlank { exception.message }
            }

            is ConstraintViolationException -> {
                exception.constraintViolations.joinToString("; ") {
                    it.message
                }.ifBlank { exception.message ?: INVALID_REQUEST }
            }

            else -> exception.message ?: INVALID_REQUEST
        }
    }
}
