package schwarz.jobs.interview.coupon.application

import schwarz.jobs.interview.coupon.domain.coupon.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.CouponRepository
import java.math.BigDecimal
import java.util.UUID

class FindCouponsUseCase(private val couponRepository: CouponRepository) {
    fun execute(findCouponsQuery: FindCouponsQuery): List<CouponDto> {
        val codes = findCouponsQuery.codes
        val coupons = if (codes.isNullOrEmpty()) {
            couponRepository.findAll()
        } else {
            couponRepository.findByCodes(codes.map(::CouponCode))
        }

        return coupons.map { it.toCouponDto() }
    }
}

data class FindCouponsQuery(val codes: List<String>?)

data class CouponDto(
    val id: UUID,
    val code: String,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)

fun Coupon.toCouponDto() = CouponDto(
    this.couponId,
    this.code.value,
    this.discount,
    this.minBasketValue,
)