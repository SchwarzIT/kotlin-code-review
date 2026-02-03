package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "basket_coupon",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["basket_id", "coupon_id"])
    ]
)
data class BasketCouponEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "basket_id", nullable = false)
    val basket: BasketEntity? = null,

    @Column(name = "coupon_id", nullable = false)
    val couponId: Long = 0,

    @Column(name = "coupon_code", nullable = false, length = 50)
    val couponCode: String = "",

    @Column(name = "discount_amount", precision = 10, scale = 2, nullable = false)
    val discountAmount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "applied_at", nullable = false)
    val appliedAt: Instant = Instant.now()
)
