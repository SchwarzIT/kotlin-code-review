package schwarz.jobs.interview.coupon.application

import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.math.BigDecimal
import java.util.UUID

class SaveCouponUseCase(private val couponRepository: CouponRepository) {
    fun execute(saveCouponCommand: SaveCouponCommand): SaveCouponResult {
        val coupon = Coupon(
            saveCouponCommand.couponId,
            CouponCode(saveCouponCommand.code),
            saveCouponCommand.discount,
            saveCouponCommand.minBasketValue,
        )
        val existing = couponRepository.findById(coupon.couponId)
        couponRepository.save(coupon)
        return if (existing == null) SaveCouponResult.Created else SaveCouponResult.Updated
    }
}

sealed class SaveCouponResult {
    object Created : SaveCouponResult()
    object Updated : SaveCouponResult()
}

data class SaveCouponCommand(
    val couponId: UUID,
    val code: String,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)