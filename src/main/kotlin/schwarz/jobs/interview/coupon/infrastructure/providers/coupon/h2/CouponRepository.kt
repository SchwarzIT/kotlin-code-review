package schwarz.jobs.interview.coupon.infrastructure.providers.coupon.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CouponRepository : JpaRepository<CouponEntity, Long> {

    fun findByCode(code: String): CouponEntity?

    fun findByCodeIn(codes: List<String>): List<CouponEntity>
}