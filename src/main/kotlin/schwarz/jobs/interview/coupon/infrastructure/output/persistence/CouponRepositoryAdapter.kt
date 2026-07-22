package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import org.springframework.stereotype.Repository
import schwarz.jobs.interview.coupon.application.coupon.port.output.CouponRepositoryPort
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.util.Optional

@Repository
class CouponRepositoryAdapter(
    private val couponJpaRepository: CouponJpaRepository,
) : CouponRepositoryPort {

    override fun findByCode(code: String): Optional<Coupon> {
        return couponJpaRepository.findByCode(code).map(CouponEntity::toDomain)
    }

    override fun findByCodes(codes: Collection<String>): List<Coupon> {
        return couponJpaRepository.findByCodeIn(codes).map(CouponEntity::toDomain)
    }

    override fun save(coupon: Coupon): Coupon {
        return couponJpaRepository.save(CouponEntity.fromDomain(coupon)).toDomain()
    }

    override fun existsByCode(code: String): Boolean {
        return couponJpaRepository.existsByCode(code)
    }
}
