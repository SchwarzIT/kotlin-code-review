package schwarz.jobs.interview.coupon.infrastructure.acceptance

import io.restassured.http.ContentType
import io.restassured.module.kotlin.extensions.Given
import io.restassured.module.kotlin.extensions.Then
import io.restassured.module.kotlin.extensions.When
import org.apache.commons.lang3.RandomStringUtils
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import schwarz.jobs.interview.coupon.infrastructure.ApplicationIntegrationTests
import schwarz.jobs.interview.coupon.infrastructure.helper.repositories.CouponRepositoryForTest
import java.math.BigDecimal
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK
import java.util.UUID
import kotlin.random.Random

class PostApplyCouponControllerAcceptanceTest : ApplicationIntegrationTests() {

    companion object {
        private val random = RandomStringUtils.insecure()
    }

    @Autowired
    protected lateinit var couponRepositoryForTest: CouponRepositoryForTest

    @AfterEach
    fun cleanUp() {
        jdbcTemplate.update("DELETE FROM coupon")
    }

    @Test
    fun `POST apply coupon returns 200 with basket when coupon exists and basket value is positive`() {
        val couponId = UUID.randomUUID().toString()
        val couponCode = random.nextAlphabetic(8)
        val discount = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue = BigDecimal(Random.nextInt(51, 200))
        couponRepositoryForTest.add(couponId, couponCode, discount, minBasketValue)

        val basketValue = BigDecimal(Random.nextInt(100, 500))

        Given {
            contentType(ContentType.JSON)
            body("""
                {
                  "basketValue": $basketValue,
                  "appliedDiscount": 0,
                  "applicationSuccessful": false
                }
            """.trimIndent())
        } When {
            post("/api/coupon/$couponCode/apply")
        } Then {
            statusCode(HTTP_OK)
            body("applicationSuccessful", equalTo(false))
            body("appliedDiscount", equalTo(discount.toFloat()))
        }
    }

    @Test
    fun `POST apply coupon returns 404 when coupon does not exist`() {
        Given {
            contentType(ContentType.JSON)
            body("""
                {
                  "basketValue": 100,
                  "appliedDiscount": 0,
                  "applicationSuccessful": false
                }
            """.trimIndent())
        } When {
            post("/api/coupon/${random.nextAlphabetic(8)}/apply")
        } Then {
            statusCode(HTTP_NOT_FOUND)
        }
    }

    @Test
    fun `POST apply coupon returns 409 when basket value is negative`() {
        val couponId = UUID.randomUUID().toString()
        val couponCode = random.nextAlphabetic(8)
        couponRepositoryForTest.add(couponId, couponCode, BigDecimal(10), BigDecimal(50))

        Given {
            contentType(ContentType.JSON)
            body("""
                {
                  "basketValue": -1,
                  "appliedDiscount": 0,
                  "applicationSuccessful": false
                }
            """.trimIndent())
        } When {
            post("/api/coupon/$couponCode/apply")
        } Then {
            statusCode(HTTP_CONFLICT)
            body(equalTo("Can't apply negative discounts"))
        }
    }
}
