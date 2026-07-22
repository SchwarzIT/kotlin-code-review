package schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import schwarz.jobs.interview.coupon.BaseObject.baseBasket
import schwarz.jobs.interview.coupon.BaseObject.baseCoupon
import schwarz.jobs.interview.coupon.application.basket.service.BasketService
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.GlobalExceptionHandler

class BasketResourceTest {

    private val basketService = mockk<BasketService>()
    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        val validator = LocalValidatorFactoryBean()
        validator.afterPropertiesSet()

        mockMvc = MockMvcBuilders
            .standaloneSetup(BasketResource(basketService))
            .setControllerAdvice(GlobalExceptionHandler())
            .setValidator(validator)
            .setMessageConverters(MappingJackson2HttpMessageConverter(jacksonObjectMapper()))
            .build()
    }

    @Test
    fun `Should apply coupon through input adapter`() {
        val basketWithAppliedCoupon = baseBasket.copy(
            applicationSuccessful = true,
            appliedDiscount = baseCoupon.discount,
            appliedCoupons = listOf(baseCoupon),
        )
        every {
            basketService.applyCoupon(1, "coupon1")
        } returns basketWithAppliedCoupon

        mockMvc.perform(
            post("/api/v1/baskets/1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"coupon1"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value(200))
            .andExpect(jsonPath("$.data.id").value(1))
            .andExpect(jsonPath("$.data.applicationSuccessful").value(true))
            .andExpect(jsonPath("$.data.appliedCoupons[0].code").value("coupon1"))

        verify { basketService.applyCoupon(1, "coupon1") }
    }
}
