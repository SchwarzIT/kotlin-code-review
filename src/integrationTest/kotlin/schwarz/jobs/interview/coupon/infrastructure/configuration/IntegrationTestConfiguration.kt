package schwarz.jobs.interview.coupon.infrastructure.configuration

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.jdbc.core.JdbcTemplate
import schwarz.jobs.interview.coupon.infrastructure.helper.repositories.CouponRepositoryForTest

@TestConfiguration
class IntegrationTestConfiguration {

    @Bean
    fun couponRepositoryForTest(jdbcTemplate: JdbcTemplate) = CouponRepositoryForTest(jdbcTemplate)
}
