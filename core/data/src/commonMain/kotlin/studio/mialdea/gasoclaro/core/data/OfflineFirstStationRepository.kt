package studio.mialdea.gasoclaro.core.data

import androidx.sqlite.SQLiteException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import studio.mialdea.gasoclaro.core.data.db.ConsultationEntity
import studio.mialdea.gasoclaro.core.data.db.ConsultationWithStations
import studio.mialdea.gasoclaro.core.data.db.StationDao
import studio.mialdea.gasoclaro.core.data.db.toDomain
import studio.mialdea.gasoclaro.core.data.db.toEntity
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult.Reason
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsSnapshot
import studio.mialdea.gasoclaro.core.network.ApiResult
import studio.mialdea.gasoclaro.core.network.MinistryApi
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * The database is the only source the app reads; the network only writes to it.
 *
 * It covers one province, straight from the official service. The whole country is 12 MB uncompressed,
 * so it will come from our own compact copy.
 */
class OfflineFirstStationRepository(
    private val api: MinistryApi,
    private val dao: StationDao,
    private val clock: Clock,
    private val provinceId: String = VALENCIA,
) : StationRepository {
    override fun observeStations(): Flow<StationsSnapshot?> = dao.observe(provinceId).map { it?.toSnapshot() }

    override suspend fun refresh(): RefreshResult = when (val result = api.stationsIn(provinceId)) {
        is ApiResult.Success -> save(result)
        ApiResult.Error.NO_CONNECTION -> RefreshResult.Failed(Reason.NO_CONNECTION)
        ApiResult.Error.UNAVAILABLE -> RefreshResult.Failed(Reason.SOURCE_UNAVAILABLE)
        ApiResult.Error.UNREADABLE -> RefreshResult.Failed(Reason.UNREADABLE_DATA)
    }

    private suspend fun save(result: ApiResult.Success): RefreshResult = try {
        dao.replace(
            consultation = ConsultationEntity(provinceId, clock.now().toEpochMilliseconds()),
            stations = result.stations.map { it.toEntity(provinceId) },
        )
        RefreshResult.Updated
    } catch (_: SQLiteException) {
        // Most likely a full disk. The transaction rolled back, so the previous prices are intact.
        RefreshResult.Failed(Reason.NOT_SAVED)
    }

    private fun ConsultationWithStations.toSnapshot() = StationsSnapshot(
        stations = stations.map { it.toDomain() },
        consultedAt = Instant.fromEpochMilliseconds(consultation.consultedAtMillis),
    )

    private companion object {
        const val VALENCIA = "46"
    }
}
