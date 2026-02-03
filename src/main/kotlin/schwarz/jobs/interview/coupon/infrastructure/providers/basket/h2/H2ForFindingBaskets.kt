package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId
import schwarz.jobs.interview.coupon.domain.basket.ports.ForFindingBaskets

@Component
class H2ForFindingBaskets(
    private val basketRepository: BasketRepository,
    private val mapper: H2BasketMapper
) : ForFindingBaskets {

    override fun findById(id: BasketId): Basket? =
        basketRepository.findById(id.value)
            .orElse(null)
            ?.let { mapper.toDomain(it) }
}