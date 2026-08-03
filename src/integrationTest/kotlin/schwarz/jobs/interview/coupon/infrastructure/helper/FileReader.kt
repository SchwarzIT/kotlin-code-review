package schwarz.jobs.interview.coupon.infrastructure.helper

object FileReader {
    fun contentOf(resource: String): String =
        this::class.java.classLoader
            .getResourceAsStream(resource)
            ?.bufferedReader()
            ?.readText()
            ?: error("Test resource not found: $resource")
}