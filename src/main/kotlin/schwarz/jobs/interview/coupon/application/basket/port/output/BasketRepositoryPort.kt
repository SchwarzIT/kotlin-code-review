package schwarz.jobs.interview.coupon.application.basket.port.output

import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import java.util.Optional

interface BasketRepositoryPort {

    fun findById(id: Long): Optional<Basket>

    fun save(basket: Basket): Basket
}
