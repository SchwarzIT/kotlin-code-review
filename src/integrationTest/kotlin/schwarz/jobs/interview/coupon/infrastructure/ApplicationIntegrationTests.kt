package schwarz.jobs.interview.coupon.infrastructure

import io.restassured.RestAssured
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import schwarz.jobs.interview.coupon.CouponApplication
import schwarz.jobs.interview.coupon.infrastructure.configuration.IntegrationTestConfiguration

@SpringBootTest(
    classes = [CouponApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("integration-test")
@Import(IntegrationTestConfiguration::class)
abstract class ApplicationIntegrationTests {

    @LocalServerPort
    protected var port: Int = 0

    @Autowired
    protected lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach
    fun setUp() {
        RestAssured.port = port
    }
}