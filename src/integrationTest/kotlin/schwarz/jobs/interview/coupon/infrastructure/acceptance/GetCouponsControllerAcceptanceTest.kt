package schwarz.jobs.interview.coupon.infrastructure.acceptance

import io.restassured.RestAssured.given
import io.restassured.http.Header
import io.restassured.module.kotlin.extensions.Given
import io.restassured.module.kotlin.extensions.Then
import io.restassured.module.kotlin.extensions.When
import org.apache.commons.lang3.RandomStringUtils
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.skyscreamer.jsonassert.JSONAssert
import org.skyscreamer.jsonassert.JSONCompareMode
import org.springframework.beans.factory.annotation.Autowired
import schwarz.jobs.interview.coupon.infrastructure.ApplicationIntegrationTests
import schwarz.jobs.interview.coupon.infrastructure.helper.builders.CouponForTest
import schwarz.jobs.interview.coupon.infrastructure.helper.builders.GetCouponsResponseBuilder
import schwarz.jobs.interview.coupon.infrastructure.helper.repositories.CouponRepositoryForTest
import java.math.BigDecimal
import java.net.HttpURLConnection.HTTP_OK
import java.util.UUID
import kotlin.comparisons.then
import kotlin.random.Random

class GetCouponsControllerAcceptanceTest : ApplicationIntegrationTests() {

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
    fun `GET coupons returns all the coupons if no coupon codes are provided`() {
        val id1 = UUID.randomUUID().toString()
        val id2 = UUID.randomUUID().toString()
        val id3 = UUID.randomUUID().toString()
        val code1 = random.nextAlphabetic(8)
        val code2 = random.nextAlphabetic(8)
        val code3 = random.nextAlphabetic(8)
        val discount1 = BigDecimal(Random.nextInt(1, 50))
        val discount2 = BigDecimal(Random.nextInt(1, 50))
        val discount3 = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue1 = BigDecimal(Random.nextInt(51, 200))
        val minBasketValue2 = BigDecimal(Random.nextInt(51, 200))
        val minBasketValue3 = BigDecimal(Random.nextInt(51, 200))

        couponRepositoryForTest.add(id1, code1, discount1, minBasketValue1)
        couponRepositoryForTest.add(id2, code2, discount2, minBasketValue2)
        couponRepositoryForTest.add(id3, code3, discount3, minBasketValue3)

        val expected = GetCouponsResponseBuilder()
            .withCoupons(
                listOf(
                    CouponForTest(id1, code1, discount1, minBasketValue1),
                    CouponForTest(id2, code2, discount2, minBasketValue2),
                    CouponForTest(id3, code3, discount3, minBasketValue3),
                )
            )
            .build()

        val response = given()
            .`when`()
            .get("/api/coupons")
            .then()
            .statusCode(HTTP_OK)

        JSONAssert.assertEquals(expected, response.extract().asString(), JSONCompareMode.LENIENT)
    }

    @Test
    fun `GET coupons returns just the matching coupons for the given codes`() {
        val id1 = UUID.randomUUID().toString()
        val id2 = UUID.randomUUID().toString()
        val id3 = UUID.randomUUID().toString()
        val code1 = random.nextAlphabetic(8)
        val code2 = random.nextAlphabetic(8)
        val code3 = random.nextAlphabetic(8)
        val discount1 = BigDecimal(Random.nextInt(1, 50))
        val discount2 = BigDecimal(Random.nextInt(1, 50))
        val discount3 = BigDecimal(Random.nextInt(1, 50))
        val minBasketValue1 = BigDecimal(Random.nextInt(51, 200))
        val minBasketValue2 = BigDecimal(Random.nextInt(51, 200))
        val minBasketValue3 = BigDecimal(Random.nextInt(51, 200))

        couponRepositoryForTest.add(id1, code1, discount1, minBasketValue1)
        couponRepositoryForTest.add(id2, code2, discount2, minBasketValue2)
        couponRepositoryForTest.add(id3, code3, discount3, minBasketValue3)

        val expected = GetCouponsResponseBuilder()
            .withCoupons(
                listOf(
                    CouponForTest(id1, code1, discount1, minBasketValue1),
                    CouponForTest(id2, code2, discount2, minBasketValue2),
                )
            )
            .build()

        val response = given()
            .queryParam("codes", "$code1,$code2")
            .`when`()
            .get("/api/coupons")
            .then()
            .statusCode(HTTP_OK)

        JSONAssert.assertEquals(expected, response.extract().asString(), JSONCompareMode.LENIENT)
    }

    @Test
    fun `GET coupons returns empty list when no coupons are found`() {
        val response = given()
            .`when`()
            .get("/api/coupons")
            .then()
            .statusCode(HTTP_OK)

        JSONAssert.assertEquals(
            """
                {
                  "coupons" : [ ]
                }
                """,
            response.extract().asString(),
            JSONCompareMode.LENIENT
        )
    }
}
