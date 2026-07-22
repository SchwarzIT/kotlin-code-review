package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface CouponJpaRepository : JpaRepository<CouponEntity, Long> {

    fun findByCode(code: String): Optional<CouponEntity>

    fun findByCodeIn(codes: Collection<String>): List<CouponEntity>

    fun existsByCode(code: String): Boolean
}
