package schwarz.jobs.interview.coupon.application.coupon.port.output

import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.util.Optional

interface CouponRepositoryPort {

    fun findByCode(code: String): Optional<Coupon>

    fun findByCodes(codes: Collection<String>): List<Coupon>

    fun save(coupon: Coupon): Coupon

    fun existsByCode(code: String): Boolean
}