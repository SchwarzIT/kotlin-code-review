package schwarz.jobs.interview.coupon.domain.basket.exception

import schwarz.jobs.interview.coupon.domain.exception.ResourceNotFoundException

class BasketNotFoundException(id: Long) : ResourceNotFoundException("Basket not found with id: $id")
