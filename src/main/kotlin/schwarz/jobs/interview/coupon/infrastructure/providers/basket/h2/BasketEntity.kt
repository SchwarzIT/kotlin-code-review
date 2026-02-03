package schwarz.jobs.interview.coupon.infrastructure.providers.basket.h2

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "basket")
data class BasketEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "amount", precision = 10, scale = 2, nullable = false)
    val amount: BigDecimal = BigDecimal.ZERO,

    @Column(name = "total_discount", precision = 10, scale = 2, nullable = false)
    val totalDiscount: BigDecimal = BigDecimal.ZERO,

    @OneToMany(
        mappedBy = "basket",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    val appliedCoupons: MutableList<BasketCouponEntity> = mutableListOf()
)
