package studio.mialdea.gasoclaro.core.domain.repository

import kotlinx.coroutines.flow.Flow
import studio.mialdea.gasoclaro.core.domain.model.Station
import kotlin.time.Instant

interface StationRepository {
    /** The last good prices, available offline. Null until the first successful [refresh]. */
    fun observeStations(): Flow<StationsSnapshot?>

    /** Asks the official source. New prices arrive through [observeStations]. */
    suspend fun refresh(): RefreshResult
}

/** [consultedAt] is when we read the official source, not when a station changed its price. */
data class StationsSnapshot(val stations: List<Station>, val consultedAt: Instant)

/** Expected failures are values, so callers are forced to decide what the user sees. */
sealed interface RefreshResult {
    data object Updated : RefreshResult

    data class Failed(val reason: Reason) : RefreshResult

    enum class Reason { NO_CONNECTION, SOURCE_UNAVAILABLE, UNREADABLE_DATA, NOT_SAVED }
}
