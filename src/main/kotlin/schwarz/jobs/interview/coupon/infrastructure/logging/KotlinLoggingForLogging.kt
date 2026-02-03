package schwarz.jobs.interview.coupon.infrastructure.logging

import mu.KotlinLogging
import org.springframework.stereotype.Component
import schwarz.jobs.interview.coupon.domain.shared.ForLogging

private val logger = KotlinLogging.logger {}

/**
 * Simple infrastructure adapter wrapping standard technical logging levels (INFO, DEBUG, ERROR).
 *
 * ARCHITECTURAL NOTE:
 * In a larger DDD system, this approach should evolve into "Semantic Logging" or "Intent-based Logging".
 * Instead of a generic `ForLogging` port, we would define specific logging ports per Aggregate
 * (e.g., `CouponLogger`, `BasketLogger`) with methods that capture the business intent rather
 * than just the severity.
 *
 * Example of the ideal approach:
 * instead of -> logger.logWarning("List is empty")
 * we use     -> couponLogger.logEmptyCouponListAttempt(codes: List<CouponCode>)
 */
@Component
class KotlinLoggingForLogging : ForLogging {
    override fun logInfo(message: String) {
      logger.info(message)
    }

    override fun logDebug(message: String) {
        logger.debug(message)
    }

    override fun logError(message: String) {
        logger.error(message)
    }

    override fun logWarning(message: String) {
        logger.warn(message)
    }
}