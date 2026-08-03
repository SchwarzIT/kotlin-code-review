package schwarz.jobs.interview.coupon.application

import schwarz.jobs.interview.coupon.domain.basket.Basket
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.math.BigDecimal

class ApplyCouponUseCase(
    private val couponRepository: CouponRepository
) {
    fun execute(applyCouponCommand: ApplyCouponCommand): BasketDto {
        val coupon = couponRepository.findByCode(CouponCode(applyCouponCommand.couponCode)) ?: throw CouponNotFoundException()

        val basket = Basket(
            applyCouponCommand.basketValue,
            applyCouponCommand.appliedDiscount,
            applyCouponCommand.applicationSuccessful,
        )

        basket.applyDiscount(coupon.discount)

        return basket.toBasketDto()
    }
}

data class ApplyCouponCommand(
    val couponCode: String,
    val basketValue: BigDecimal,
    val appliedDiscount: BigDecimal,
    val applicationSuccessful: Boolean,
)

data class BasketDto(
    val value: BigDecimal,
    val appliedDiscount: BigDecimal,
    val applicationSuccessful: Boolean,
)

fun Basket.toBasketDto(): BasketDto = BasketDto(
    this.value,
    this.appliedDiscount,
    this.applicationSuccessful
)
