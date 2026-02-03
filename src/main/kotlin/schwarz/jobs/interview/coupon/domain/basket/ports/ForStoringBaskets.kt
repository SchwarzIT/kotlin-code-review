package schwarz.jobs.interview.coupon.domain.basket.ports

import schwarz.jobs.interview.coupon.domain.basket.model.Basket

interface ForStoringBaskets {
    fun save(basket: Basket): Basket
}