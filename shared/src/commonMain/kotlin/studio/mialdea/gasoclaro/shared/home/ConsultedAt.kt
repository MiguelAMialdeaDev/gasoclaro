package studio.mialdea.gasoclaro.shared.home

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** When the prices were consulted, as a person would say it. [time] is local, already as "18:05". */
sealed interface ConsultedAt {
    val time: String

    data class Today(override val time: String) : ConsultedAt

    data class Yesterday(override val time: String) : ConsultedAt

    /** [month] goes from 1 to 12. */
    data class Earlier(val day: Int, val month: Int, override val time: String) : ConsultedAt
}

/** Compares calendar days, not hours: 23:50 is "yesterday" twenty minutes later. */
internal fun Instant.toConsultedAt(now: Instant, timeZone: TimeZone): ConsultedAt {
    val moment = toLocalDateTime(timeZone)
    return when (moment.date.daysUntil(now.toLocalDateTime(timeZone).date)) {
        0 -> ConsultedAt.Today(moment.clockTime())
        1 -> ConsultedAt.Yesterday(moment.clockTime())
        else -> ConsultedAt.Earlier(moment.day, moment.month.number, moment.clockTime())
    }
}

private fun LocalDateTime.clockTime() = "${hour.twoDigits()}:${minute.twoDigits()}"

private fun Int.twoDigits(): String = toString().padStart(2, '0')
