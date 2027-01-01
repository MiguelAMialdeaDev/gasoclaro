package studio.mialdea.gasoclaro.shared.home

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class ConsultedAtTest {
    // 23:50 on 31 December in Spain.
    private val consulted = Instant.parse("2026-12-31T22:50:00Z")

    @Test
    fun theDayChangesAtLocalMidnight() {
        assertEquals(ConsultedAt.Today("23:50"), seenAt("2026-12-31T22:59:00Z"))
        assertEquals(ConsultedAt.Yesterday("23:50"), seenAt("2026-12-31T23:01:00Z"))
        assertEquals(ConsultedAt.Yesterday("23:50"), seenAt("2027-01-01T22:59:00Z"))
    }

    @Test
    fun olderPricesCarryTheirDate() {
        assertEquals(ConsultedAt.Earlier(day = 31, month = 12, time = "23:50"), seenAt("2027-01-02T09:00:00Z"))
    }

    private fun seenAt(now: String) = consulted.toConsultedAt(Instant.parse(now), TimeZone.of("UTC+1"))
}
