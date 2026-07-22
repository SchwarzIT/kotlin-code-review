package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface BasketJpaRepository : JpaRepository<BasketEntity, Long>
