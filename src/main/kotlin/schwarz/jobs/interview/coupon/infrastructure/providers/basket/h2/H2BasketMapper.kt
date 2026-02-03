package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.basket.model.AppliedCoupon
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponId
import schwarz.jobs.interview.coupon.domain.shared.model.Money

@Component
class H2BasketMapper {

    fun toDomain(entity: BasketEntity): Basket =
        Basket(
            id = entity.id?.let { BasketId(it) },
            amount = Money(entity.amount),
            appliedCoupons = entity.appliedCoupons.map { basketCouponToDomain(it) }
        )

    fun toEntity(basket: Basket): BasketEntity {
        val basketEntity = BasketEntity(
            id = basket.id?.value,
            amount = basket.amount.amount,
            totalDiscount = basket.totalDiscount.amount,
            appliedCoupons = mutableListOf()
        )

        val basketCouponEntities = basket.appliedCoupons.map {
            basketCouponToEntity(it, basketEntity)
        }
        basketEntity.appliedCoupons.addAll(basketCouponEntities)

        return basketEntity
    }

    private fun basketCouponToDomain(entity: BasketCouponEntity): AppliedCoupon =
        AppliedCoupon(
            id = CouponId(entity.couponId),
            code = CouponCode(entity.couponCode),
            discountAmount = Money(entity.discountAmount),
            appliedAt = entity.appliedAt
        )

    private fun basketCouponToEntity(
        appliedCoupon: AppliedCoupon,
        basketEntity: BasketEntity
    ): BasketCouponEntity =
        BasketCouponEntity(
            id = null,
            basket = basketEntity,
            couponId = appliedCoupon.id.value,
            couponCode = appliedCoupon.code.value,
            discountAmount = appliedCoupon.discountAmount.amount,
            appliedAt = appliedCoupon.appliedAt
        )
}