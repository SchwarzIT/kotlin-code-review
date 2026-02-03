package schwarz.jobs.interview.coupon.domain.shared

interface ForLogging {
    fun logInfo(message: String)
    fun logDebug(message: String)
    fun logError(message: String)
    fun logWarning(message: String)
}