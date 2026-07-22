package schwarz.jobs.interview.coupon.infrastructure.input.controllers.basket

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class BasketResourceValidationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `Should reject non-positive basket id`() {
        mockMvc.perform(
            post("/api/v1/baskets/0/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"TEST1"}"""),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun `Should reject blank coupon code`() {
        mockMvc.perform(
            post("/api/v1/baskets/1/coupons")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":" "}"""),
        ).andExpect(status().isBadRequest)
    }
}
