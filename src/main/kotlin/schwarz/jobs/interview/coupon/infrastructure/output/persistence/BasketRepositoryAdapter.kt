package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.springframework.stereotype.Repository
import schwarz.jobs.interview.coupon.application.basket.port.output.BasketRepositoryPort
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import java.util.Optional

@Repository
class BasketRepositoryAdapter(
    private val basketJpaRepository: BasketJpaRepository,
    private val couponJpaRepository: CouponJpaRepository,
) : BasketRepositoryPort {

    override fun findById(id: Long): Optional<Basket> {
        return basketJpaRepository.findById(id).map(BasketEntity::toDomain)
    }

    override fun save(basket: Basket): Basket {
        val basketEntity = basket.id
            ?.let { basketJpaRepository.findById(it).orElse(BasketEntity(id = it)) }
            ?: BasketEntity()

        basketEntity.value = basket.value
        basketEntity.appliedDiscount = basket.appliedDiscount
        basketEntity.applicationSuccessful = basket.applicationSuccessful

        val appliedCouponCodes = basket.appliedCoupons.map { it.code }
        val appliedCouponEntities = when {
            appliedCouponCodes.isEmpty() -> emptyList()
            else -> couponJpaRepository.findByCodeIn(appliedCouponCodes)
        }

        basketEntity.appliedCoupons.clear()
        basketEntity.appliedCoupons.addAll(appliedCouponEntities)

        return basketJpaRepository.save(basketEntity).toDomain()
    }
}
