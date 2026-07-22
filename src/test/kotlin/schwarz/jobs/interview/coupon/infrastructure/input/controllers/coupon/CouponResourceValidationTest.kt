package schwarz.jobs.interview.coupon.infrastructure.input.controllers.coupon

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class CouponResourceValidationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `Should reject coupon with non-positive minimum basket value`() {
        mockMvc.perform(
            post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "code": "TEST1",
                      "discount": 10.00,
                      "minBasketValue": 0
                    }
                    """.trimIndent(),
                ),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `Should reject coupon with discount greater than minimum basket value`() {
        mockMvc.perform(
            post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "code": "TEST1",
                      "discount": 20.00,
                      "minBasketValue": 10.00
                    }
                    """.trimIndent(),
                ),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `Should reject coupon with existing code`() {
        mockMvc.perform(
            post("/api/v1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "code": "TEST1",
                      "discount": 10.00,
                      "minBasketValue": 50.00
                    }
                    """.trimIndent(),
                ),
        ).andExpect(status().isConflict)
    }

    @Test
    fun `Should reject coupon lookup without codes`() {
        mockMvc.perform(
            get("/api/v1/coupons"),
        ).andExpect(status().isBadRequest)
    }
}
