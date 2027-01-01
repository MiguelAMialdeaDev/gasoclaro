package studio.mialdea.gasoclaro.core.data

import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult.Reason
import studio.mialdea.gasoclaro.core.network.ApiResult
import studio.mialdea.gasoclaro.core.network.MinistryApi
import kotlin.time.Clock

/**
 * Reads one province straight from the official source.
 *
 * Temporary on purpose: the whole country is 12 MB uncompressed, so it will come from our own
 * compact snapshot, with a local database as the single source of truth for the UI.
 */
class OfficialStationRepository(
    private val api: MinistryApi,
    private val clock: Clock,
    private val provinceId: String = VALENCIA,
) : StationRepository {
    override suspend fun fetchStations(): StationsResult = when (val result = api.stationsIn(provinceId)) {
        is ApiResult.Success -> StationsResult.Success(result.stations, consultedAt = clock.now())
        ApiResult.Error.NO_CONNECTION -> StationsResult.Failure(Reason.NO_CONNECTION)
        ApiResult.Error.UNAVAILABLE -> StationsResult.Failure(Reason.SOURCE_UNAVAILABLE)
        ApiResult.Error.UNREADABLE -> StationsResult.Failure(Reason.UNREADABLE_DATA)
    }

    private companion object {
        const val VALENCIA = "46"
    }
}
