package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import schwarz.jobs.interview.coupon.domain.coupon.model.Coupon
import java.math.BigDecimal

@Entity
@Table(name = "coupons")
open class CouponEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null,

    @Column(name = "code", nullable = false, unique = true)
    open var code: String = "",

    @Column(name = "discount", precision = 10, scale = 2, nullable = false)
    open var discount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "min_basket_value", precision = 10, scale = 2, nullable = false)
    open var minBasketValue: BigDecimal = BigDecimal.ZERO,
) {
    fun toDomain(): Coupon {
        return Coupon(
            id = id,
            code = code,
            discount = discount,
            minBasketValue = minBasketValue,
        )
    }

    companion object {
        fun fromDomain(coupon: Coupon): CouponEntity {
            return CouponEntity(
                id = coupon.id,
                code = coupon.code,
                discount = coupon.discount,
                minBasketValue = coupon.minBasketValue,
            )
        }
    }
}
