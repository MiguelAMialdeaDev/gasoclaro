package studio.mialdea.gasoclaro.core.domain.repository

import studio.mialdea.gasoclaro.core.domain.model.Station
import kotlin.time.Instant

interface StationRepository {
    suspend fun fetchStations(): StationsResult
}

/** Expected failures are values, so callers are forced to decide what the user sees. */
sealed interface StationsResult {
    /** [consultedAt] is when we read the official source, not when a station changed its price. */
    data class Success(val stations: List<Station>, val consultedAt: Instant) : StationsResult

    data class Failure(val reason: Reason) : StationsResult

    enum class Reason { NO_CONNECTION, SOURCE_UNAVAILABLE, UNREADABLE_DATA }
}
