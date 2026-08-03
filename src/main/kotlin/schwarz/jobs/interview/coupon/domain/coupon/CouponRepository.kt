package schwarz.jobs.interview.coupon.domain.coupon

import java.util.UUID
import kotlin.jvm.Throws

interface CouponRepository {
    fun findAll(): List<Coupon>
    fun findById(id: UUID): Coupon?
    fun findByCode(code: CouponCode): Coupon?
    @Throws(CouponAlreadyExists::class)
    fun save(coupon: Coupon): Coupon
    fun findByCodes(codes: List<CouponCode>): List<Coupon>
}