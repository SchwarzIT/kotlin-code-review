package schwarz.jobs.interview.coupon.infrastructure.helper.builders

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import schwarz.jobs.interview.coupon.infrastructure.helper.FileReader
import java.math.BigDecimal

class GetCouponsResponseBuilder {
    private val objectMapper = ObjectMapper()
    private val response = objectMapper.readTree(FileReader.contentOf("fixtures/get-coupons/response.json"))

    fun withCoupons(coupons: List<CouponForTest>): GetCouponsResponseBuilder {
        val arr = (response as ObjectNode).putArray("coupons")
        coupons.forEach { coupon ->
            val item = objectMapper.createObjectNode()
            item.put("id", coupon.id)
            item.put("code", coupon.code)
            item.put("discount", coupon.discount)
            item.put("minBasketValue", coupon.minBasketValue)
            arr.add(item)
        }
        return this
    }

    fun build(): String = response.toString()
}

data class CouponForTest(
    val id: String,
    val code: String,
    val discount: BigDecimal,
    val minBasketValue: BigDecimal,
)
