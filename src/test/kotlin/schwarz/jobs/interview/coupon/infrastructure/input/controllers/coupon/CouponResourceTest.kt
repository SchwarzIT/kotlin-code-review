package schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import schwarz.jobs.interview.coupon.BaseObject.baseCoupon
import schwarz.jobs.interview.coupon.application.coupon.service.CouponService
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.infrastructure.input.controllers.GlobalExceptionHandler
import java.math.BigDecimal

class CouponResourceTest {

    private val couponService = mockk<CouponService>()
    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setUp() {
        val validator = LocalValidatorFactoryBean()
        validator.afterPropertiesSet()

        mockMvc = MockMvcBuilders
            .standaloneSetup(CouponResource(couponService))
            .setControllerAdvice(GlobalExceptionHandler())
            .setValidator(validator)
            .setMessageConverters(MappingJackson2HttpMessageConverter(jacksonObjectMapper()))
            .build()
    }

    @Test
    fun `Should create coupon through input adapter`() {
        every {
            couponService.createCoupon(
                match {
                    it.code == "coupon1" &&
                        it.discount.compareTo(BigDecimal("1.0")) == 0 &&
                        it.minBasketValue.compareTo(BigDecimal("50.0")) == 0
                },
            )
        } returns baseCoupon

        mockMvc.perform(
            post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "code": "coupon1",
                      "discount": 1.0,
                      "minBasketValue": 50.0
                    }
                    """.trimIndent(),
                ),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.status").value(201))
            .andExpect(jsonPath("$.data.code").value("coupon1"))
            .andExpect(jsonPath("$.data.discount").value(1.0))
            .andExpect(jsonPath("$.data.minBasketValue").value(50.0))

        verify {
            couponService.createCoupon(
                match {
                    it.code == "coupon1" &&
                        it.discount.compareTo(BigDecimal("1.0")) == 0 &&
                        it.minBasketValue.compareTo(BigDecimal("50.0")) == 0
                },
            )
        }
    }

    @Test
    fun `Should get coupons through input adapter`() {
        val secondCoupon = Coupon(
            id = 101,
            code = "coupon2",
            discount = BigDecimal("2.0"),
            minBasketValue = BigDecimal("60.0"),
        )
        every {
            couponService.getCoupons(listOf("coupon1", "coupon2"))
        } returns listOf(baseCoupon, secondCoupon)

        mockMvc.perform(
            get("/api/v1/coupons")
                .param("codes", "coupon1", "coupon2"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value(200))
            .andExpect(jsonPath("$.data[0].code").value("coupon1"))
            .andExpect(jsonPath("$.data[1].code").value("coupon2"))

        verify { couponService.getCoupons(listOf("coupon1", "coupon2")) }
    }
}
