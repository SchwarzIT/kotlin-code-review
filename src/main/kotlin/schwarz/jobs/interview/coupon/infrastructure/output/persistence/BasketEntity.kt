package schwarz.jobs.interview.coupon.infrastructure.output.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import schwarz.jobs.interview.coupon.domain.basket.model.Basket
import java.math.BigDecimal

@Entity
@Table(name = "baskets")
open class BasketEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null,

    @Column(name = "basket_value", precision = 10, scale = 2, nullable = false)
    open var value: BigDecimal = BigDecimal.ZERO,

    @Column(name = "applied_discount", precision = 10, scale = 2, nullable = false)
    open var appliedDiscount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "application_successful", nullable = false)
    open var applicationSuccessful: Boolean = false,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "basket_coupon",
        joinColumns = [JoinColumn(name = "basket_id")],
        inverseJoinColumns = [JoinColumn(name = "coupon_id")],
    )
    open var appliedCoupons: MutableSet<CouponEntity> = mutableSetOf(),
) {
    fun toDomain(): Basket {
        return Basket(
            id = id,
            value = value,
            appliedDiscount = appliedDiscount,
            applicationSuccessful = applicationSuccessful,
            appliedCoupons = appliedCoupons.map(CouponEntity::toDomain),
        )
    }
}
