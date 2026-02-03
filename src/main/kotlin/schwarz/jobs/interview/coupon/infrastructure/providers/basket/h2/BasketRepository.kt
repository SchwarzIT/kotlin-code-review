package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BasketRepository : JpaRepository<BasketEntity, Long> {

}