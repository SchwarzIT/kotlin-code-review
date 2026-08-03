package schwarz.jobs.interview.coupon.infrastructure.configuration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import schwarz.jobs.interview.coupon.application.ApplyCouponUseCase
import schwarz.jobs.interview.coupon.application.FindCouponsUseCase
import schwarz.jobs.interview.coupon.application.SaveCouponUseCase
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository

@Configuration
class CouponConfiguration {

    @Bean
    fun saveCouponUseCase(couponRepository: CouponRepository) =
        SaveCouponUseCase(couponRepository)

    @Bean
    fun findCouponsUseCase(couponRepository: CouponRepository) =
        FindCouponsUseCase(couponRepository)

    @Bean
    fun applyCouponUseCase(couponRepository: CouponRepository) =
        ApplyCouponUseCase(couponRepository)
}