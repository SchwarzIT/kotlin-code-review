package schwarz.jobs.interview.coupon

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication


/**
 * ARCHITECTURAL DECISION: Servlet Stack (Spring MVC) vs Reactive Stack (Spring WebFlux).
 *
 * I have intentionally selected the blocking Servlet stack for this service.
 *
 * Rationale:
 * 1. **Domain Complexity vs. Infra Complexity**: The primary goal of this assignment is to demonstrate
 * DDD patterns and business logic clarity. The imperative programming model allows for
 * easier reasoning about the domain flow without the cognitive load of Reactive Streams.
 *
 * 2. **Pragmatism**: For a service of this size and scope, a reactive approach would
 *  * constitute over-engineering and introduce unnecessary accidental complexity. The selected
 *  * stack is the most direct path to a robust, maintainable, and domain-centric solution.
 */
@SpringBootApplication
class CouponApplication

fun main(args: Array<String>) {
    runApplication<CouponApplication>(*args)
}
