package schwarz.jobs.interview.coupon.infrastructure.acceptance

import io.restassured.http.ContentType
import io.restassured.module.kotlin.extensions.Given
import io.restassured.module.kotlin.extensions.Then
import io.restassured.module.kotlin.extensions.When
import org.apache.commons.lang3.RandomStringUtils
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import schwarz.jobs.interview.coupon.infrastructure.ApplicationIntegrationTests
import schwarz.jobs.interview.coupon.infrastructure.helper.repositories.CouponRepositoryForTest
import java.math.BigDecimal
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_CREATED
import java.net.HttpURLConnection.HTTP_OK
import java.util.UUID
import kotlin.random.Random

class PutCouponsControllerAcceptanceTest : ApplicationIntegrationTests() {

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
    fun `PUT coupons creates a coupon and returns 200 with the created coupon response`() {
        val couponId = UUID.randomUUID().toString()
        val code = random.nextAlphabetic(8)
        val discount = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue = BigDecimal(Random.nextInt(51, 200))

        Given {
            contentType(ContentType.JSON)
            body("""
                {
                  "code": "$code",
                  "discount": $discount,
                  "minBasketValue": $minBasketValue
                }
            """.trimIndent())
        } When {
            put("/api/coupons/$couponId")
        } Then {
            statusCode(HTTP_CREATED)
        }

        assertTrue(couponRepositoryForTest.exists(couponId, code, discount, minBasketValue))
    }

    @Test
    fun `PUT coupons updates an existing coupon and returns 200`() {
        val couponId = UUID.randomUUID().toString()
        val code = random.nextAlphabetic(8)
        val initialDiscount = BigDecimal(Random.nextInt(1, 25))
        val initialMinBasketValue = BigDecimal(Random.nextInt(51, 100))
        couponRepositoryForTest.add(couponId, code, initialDiscount, initialMinBasketValue)

        val updatedDiscount = BigDecimal(Random.nextInt(26, 50))
        val updatedMinBasketValue = BigDecimal(Random.nextInt(101, 200))

        Given {
            contentType(ContentType.JSON)
            body("""
                {
                    "code":"$code",
                    "discount":$updatedDiscount,
                    "minBasketValue":$updatedMinBasketValue
                }
                """.trimIndent())
        } When {
            put("/api/coupons/$couponId")
        } Then {
            statusCode(HTTP_OK)
        }

        assertTrue(couponRepositoryForTest.exists(couponId, code, updatedDiscount, updatedMinBasketValue))
    }

    @Test
    fun `PUT coupons returns 409 when the code already belongs to a different coupon`() {
        val existingCouponId = UUID.randomUUID().toString()
        val duplicateCode = random.nextAlphabetic(8)
        couponRepositoryForTest.add(existingCouponId, duplicateCode, BigDecimal(10), BigDecimal(50))

        val newCouponId = UUID.randomUUID().toString()

        Given {
            contentType(ContentType.JSON)
            body("""
                {
                    "code":"$duplicateCode",
                    "discount":5,
                    "minBasketValue":20
                }
                """.trimIndent())
        } When {
            put("/api/coupons/$newCouponId")
        } Then {
            statusCode(HTTP_CONFLICT)
            body(equalTo("Coupon code $duplicateCode already exists"))
        }
    }
}
