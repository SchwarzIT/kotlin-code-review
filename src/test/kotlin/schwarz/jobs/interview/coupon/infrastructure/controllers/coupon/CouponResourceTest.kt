package schwarz.jobs.interview.coupon.infrastructure.controllers.coupon

import com.fasterxml.jackson.databind.ObjectMapper
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.verify
import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.`is`
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import schwarz.jobs.interview.coupon.application.coupon.CouponService
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import schwarz.jobs.interview.coupon.infrastructure.controllers.coupon.dto.CreateCouponRequest
import schwarz.jobs.interview.coupon.infrastructure.controllers.error.GlobalExceptionHandler
import java.math.BigDecimal

@WebMvcTest(CouponResource::class)
@AutoConfigureMockMvc
@Import(CouponDtoMapper::class, GlobalExceptionHandler::class)
class CouponResourceTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockkBean
    lateinit var couponService: CouponService
    
    var contextPath = "/api/v2/coupons"

    private fun aCouponDto(code: String) = CreateCouponRequest(
        code = code,
        discount = BigDecimal("10.00"),
        minBasketValue = BigDecimal("50.00")
    )

    @Test
    fun `should create coupon and return 201 Created`() {
        // Given
        val requestDto = aCouponDto("NEW-PROMO")

        val createdCoupon = Coupon(
            id = CouponId(1L),
            code = CouponCode("NEW-PROMO"),
            discount = BigDecimal("10.00"),
            minBasketValue = Money(BigDecimal("50.00"))
        )

        every {
            couponService.createCoupon(
                CouponCode(requestDto.code),
                requestDto.discount,
                Money(requestDto.minBasketValue)
            )
        } returns createdCoupon

        // When / Then
        mockMvc.perform(
            post("$contextPath/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto))
        )
            .andExpect(status().isCreated)
            .andExpect(header().string("Location", "/coupons/NEW-PROMO")) // Header Location
            .andExpect(jsonPath("$.code", `is`("NEW-PROMO")))
            .andExpect(jsonPath("$.discount", `is`(10.00)))
            .andExpect(jsonPath("$.minBasketValue", `is`(50.00)))

        verify(exactly = 1) {
            couponService.createCoupon(
                match { it.value == requestDto.code },
                match { it.compareTo(requestDto.discount) == 0 },
                match {it == Money(requestDto.minBasketValue)}
            )
        }
    }


    @Test
    fun `should get coupons by codes and return 200 OK`() {
        // Given
        val code1 = "SUMMER"
        val code2 = "WINTER"
        val codesParam = "$code1,$code2"

        val domainCoupons = listOf(
            Coupon(
                id = CouponId(1L),
                code = CouponCode(code1),
                discount = BigDecimal.TEN,
                minBasketValue = Money.ZERO
            ),
            Coupon(id = CouponId(2L), code = CouponCode(code2), discount = BigDecimal.ONE, minBasketValue = Money.ZERO)
        )

        every { couponService.getCoupons(any()) } returns domainCoupons

        // When / Then
        mockMvc.perform(
            get(contextPath)
                .param("codes", codesParam)
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<Any>(2)))
            .andExpect(jsonPath("$[0].code", `is`(code1)))
            .andExpect(jsonPath("$[1].code", `is`(code2)))

        verify(exactly = 1) {
            couponService.getCoupons(match { list ->
                list.map { it.value }.containsAll(listOf(code1, code2))
            })
        }
    }

    @Test
    fun `should return empty list when no coupons found`() {
        // Given
        every { couponService.getCoupons(any()) } returns emptyList()

        // When / Then
        mockMvc.perform(
            get(contextPath)
                .param("codes", "UNKNOWN")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$", hasSize<Any>(0)))
    }

    @Test
    fun `should return 400 Bad Request when creating invalid coupon`() {
        // Given
        val invalidDto = CreateCouponRequest(code = "", discount = BigDecimal.TEN, minBasketValue = BigDecimal.ZERO)

        // When / Then
        mockMvc.perform(
            post("$contextPath/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto))
        )
            .andExpect(status().isBadRequest)

        verify(exactly = 0) { couponService.createCoupon(any(), any(), any()) }
    }
}
