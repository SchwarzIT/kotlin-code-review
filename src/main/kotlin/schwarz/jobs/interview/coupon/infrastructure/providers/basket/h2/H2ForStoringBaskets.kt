package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.ports.ForStoringBaskets

@Component
class H2ForStoringBaskets(
    private val basketRepository: BasketRepository,
    private val mapper: H2BasketMapper
) : ForStoringBaskets {

    override fun save(basket: Basket): Basket {
        val entity = mapper.toEntity(basket)
        val saved = basketRepository.save(entity)
        return mapper.toDomain(saved)
    }
}