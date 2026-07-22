package schwarz.jobs.interview.coupon.application.basket.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import schwarz.jobs.interview.coupon.application.basket.port.output.BasketRepositoryPort
import schwarz.jobs.interview.coupon.application.coupon.service.CouponService
import schwarz.jobs.interview.coupon.domain.basket.exception.BasketNotFoundException
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.coupon.service.CouponDomainService

@Service
class BasketService(
    private val basketRepositoryPort: BasketRepositoryPort,
    private val couponService: CouponService,
) {
    private val couponDomainService = CouponDomainService()

    @Transactional
    fun applyCoupon(basketId: Long, couponCode: String): Basket {
        val basket = getBasket(basketId)
        val coupon = couponService.getCoupon(couponCode)
        val updatedBasket = couponDomainService.applyCoupon(basket, coupon)

        return basketRepositoryPort.save(updatedBasket)
    }

    private fun getBasket(id: Long): Basket {
        return basketRepositoryPort.findById(id).orElseThrow { BasketNotFoundException(id) }
    }
}
