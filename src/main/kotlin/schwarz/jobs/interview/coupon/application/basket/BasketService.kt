package schwarz.jobs.interview.coupon.application.basket

import org.springframework.stereotype.Service
import schwarz.jobs.interview.coupon.domain.basket.exceptions.BasketNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.exceptions.CouponNotApplicableException
import schwarz.jobs.interview.coupon.domain.coupon.exceptions.CouponNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.basket.ports.ForFindingBaskets
import schwarz.jobs.interview.coupon.domain.basket.ports.ForStoringBaskets
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForFindingCoupons
import schwarz.jobs.interview.coupon.domain.shared.ForLogging

@Service
class BasketService(
    private val finding: ForFindingBaskets,
    private val storing: ForStoringBaskets,
    private val findingCoupons: ForFindingCoupons,
    private val logger: ForLogging
) {

    fun applyCoupon(basketId: BasketId, couponCode: CouponCode): Basket {
        logger.logInfo("Applying coupon ${couponCode.value} to basket ${basketId.value}")

        val basket = finding.findById(basketId)
            ?: throw BasketNotFoundException("Basket ${basketId.value} not found")

        val coupon = findingCoupons.findByCode(couponCode)
            ?: throw CouponNotFoundException("Coupon ${couponCode.value} not found")

        val updatedBasket = try {
            basket.applyCoupon(coupon)
        } catch (e: IllegalArgumentException) {
            logger.logError("Failed to apply coupon: ${e.message}")
            throw CouponNotApplicableException(e.message ?: "Coupon cannot be applied", e)
        }

        val savedBasket = storing.save(updatedBasket)

        logger.logInfo("Coupon ${coupon.code.value} applied successfully to basket ${basket.id?.value}")

        return savedBasket
    }
}