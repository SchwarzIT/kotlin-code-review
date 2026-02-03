package schwarz.jobs.interview.coupon.application.coupon

import org.springframework.stereotype.Service
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import schwarz.jobs.interview.coupon.domain.coupon.model.CouponCode
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForFindingCoupons
import schwarz.jobs.interview.coupon.domain.coupon.ports.ForStoringCoupons
import schwarz.jobs.interview.coupon.domain.shared.ForLogging
import schwarz.jobs.interview.coupon.domain.shared.model.Money
import java.math.BigDecimal

@Service
class CouponService(
    private val finding: ForFindingCoupons,
    private val storing: ForStoringCoupons,
    private val logger: ForLogging
) {

    fun createCoupon(
        code: CouponCode,
        discount: BigDecimal,
        minBasketValue: Money
    ): Coupon {
        logger.logInfo("Creating coupon $code")

        val existing = finding.findByCode(code)
        if (existing != null) {
            logger.logWarning("Coupon $code already exists!")
            return existing
        }

        val aggregate = Coupon(
            id = null,
            code = code,
            discount = discount,
            minBasketValue = minBasketValue,
        )

        logger.logInfo("Coupon $code created!")
        return storing.store(aggregate)
    }

    fun getCoupons(codes: List<CouponCode>): List<Coupon> {
        if (codes.isEmpty()) {
            // It can reflect a possible attack
            logger.logWarning("Requesting empty coupon list!")
            return emptyList()
        }
        logger.logInfo("Requesting ${codes.size} coupon list!")

        return finding.findByCodes(codes)
    }

}