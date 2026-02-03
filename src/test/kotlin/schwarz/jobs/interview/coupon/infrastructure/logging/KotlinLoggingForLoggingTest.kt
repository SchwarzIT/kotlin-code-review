package schwarz.jobs.interview.coupon.infrastructure.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory

class KotlinLoggingForLoggingTest {

    private val adapter = KotlinLoggingForLogging()

    private lateinit var listAppender: ListAppender<ILoggingEvent>

    @BeforeEach
    fun setUp() {
        val logger = LoggerFactory.getLogger(KotlinLoggingForLogging::class.java) as Logger

        listAppender = ListAppender()
        listAppender.start()

        logger.detachAndStopAllAppenders()
        logger.addAppender(listAppender)

        logger.level = Level.TRACE
    }

    @Test
    fun `should log info with correct message`() {
        // Given
        val message = "This is an info message"

        // When
        adapter.logInfo(message)

        // Then
        val logs = listAppender.list
        assertEquals(1, logs.size)
        assertEquals(Level.INFO, logs[0].level)
        assertEquals(message, logs[0].formattedMessage)
    }

    @Test
    fun `should log debug with correct message`() {
        // Given
        val message = "This is a debug message"

        // When
        adapter.logDebug(message)

        // Then
        val logs = listAppender.list
        assertEquals(1, logs.size)
        assertEquals(Level.DEBUG, logs[0].level)
        assertEquals(message, logs[0].formattedMessage)
    }

    @Test
    fun `should log error with correct message`() {
        // Given
        val message = "Critical failure"

        // When
        adapter.logError(message)

        // Then
        val logs = listAppender.list
        assertEquals(1, logs.size)
        assertEquals(Level.ERROR, logs[0].level)
        assertEquals(message, logs[0].formattedMessage)
    }

    @Test
    fun `should log warning with correct message`() {
        // Given
        val message = "Be careful"

        // When
        adapter.logWarning(message)

        // Then
        val logs = listAppender.list
        assertEquals(1, logs.size)
        assertEquals(Level.WARN, logs[0].level)
        assertEquals(message, logs[0].formattedMessage)
    }
}