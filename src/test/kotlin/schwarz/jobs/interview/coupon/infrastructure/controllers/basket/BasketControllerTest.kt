package schwarz.jobs.interview.coupon.infrastructure.controllers.basket

import com.fasterxml.jackson.databind.ObjectMapper
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import schwarz.jobs.interview.coupon.application.basket.BasketService
import schwarz.jobs.interview.coupon.domain.basket.exceptions.BasketNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.exceptions.CouponNotApplicableException
import schwarz.jobs.interview.coupon.domain.basket.model.AppliedCoupon
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import schwarz.jobs.interview.coupon.infrastructure.controllers.basket.dto.ApplyCouponRequest
import schwarz.jobs.interview.coupon.infrastructure.controllers.error.GlobalExceptionHandler
import java.math.BigDecimal
import java.time.Instant

@WebMvcTest(BasketController::class)
@AutoConfigureMockMvc
@Import(BasketDtoMapper::class, GlobalExceptionHandler::class)
class BasketControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockkBean
    lateinit var basketService: BasketService

    val contextPath = "/api/v2/baskets"

    @Test
    fun `should apply coupon and return 200 OK with updated basket`() {
        // Given
        val basketId = 12345L
        val couponCode = "SUMMER2025"
        val request = ApplyCouponRequest(couponCode = couponCode)

        val updatedBasket = Basket(
            id = BasketId(basketId),
            amount = Money(BigDecimal("100.00")),
            appliedCoupons = listOf(
                AppliedCoupon(
                    id = CouponId(1L),
                    code = CouponCode(couponCode),
                    discountAmount = Money(BigDecimal("10.00")),
                    appliedAt = Instant.now()
                )
            )
        )

        every { basketService.applyCoupon(any(), any()) } returns updatedBasket

        // When / Then
        mockMvc.perform(
            post("$contextPath/$basketId/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id", `is`(basketId.toInt())))
            .andExpect(jsonPath("$.amount", `is`(100.00)))
            .andExpect(jsonPath("$.appliedCoupons", hasSize<Any>(1)))
            .andExpect(jsonPath("$.appliedCoupons[0].code", `is`(couponCode)))

        verify(exactly = 1) {
            basketService.applyCoupon(
                match { it.value == basketId },
                match { it.value == couponCode }
            )
        }
    }

    @Test
    fun `should return 404 Not Found when basket does not exist`() {
        // Given
        val basketId = 999L
        val request = ApplyCouponRequest(couponCode = "PROMO")

        every { basketService.applyCoupon(any(), any()) } throws BasketNotFoundException("Basket $basketId not found")

        // When / Then
        mockMvc.perform(
            post("$contextPath/$basketId/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message", `is`("Basket $basketId not found")))
    }

    @Test
    fun `should return 400 Bad Request when business rule is violated`() {
        // Given
        val basketId = 100L
        val request = ApplyCouponRequest(couponCode = "EXPIRED")

        every { basketService.applyCoupon(any(), any()) } throws CouponNotApplicableException("Coupon is expired")

        // When / Then
        mockMvc.perform(
            post("$contextPath/$basketId/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message", `is`("Coupon is expired")))
    }

    @Test
    fun `should return 400 Bad Request when coupon code format is invalid`() {
        // Given
        val basketId = 1L
        val invalidRequest = ApplyCouponRequest(couponCode = "")

        // When / Then
        mockMvc.perform(
            post("$contextPath/$basketId/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest))
        )
            .andExpect(status().isBadRequest)

        verify(exactly = 0) { basketService.applyCoupon(any(), any()) }
    }
}