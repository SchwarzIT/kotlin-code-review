package schwarz.jobs.interview.coupon.domain.basket.ports

import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import schwarz.jobs.interview.coupon.domain.basket.model.BasketId

interface ForFindingBaskets {
    fun findById(id: BasketId): Basket?
}