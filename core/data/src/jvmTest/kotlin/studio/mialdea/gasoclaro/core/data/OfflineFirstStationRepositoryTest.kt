package studio.mialdea.gasoclaro.core.data

import androidx.room3.Room
import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import studio.mialdea.gasoclaro.core.data.db.ConsultationEntity
import studio.mialdea.gasoclaro.core.data.db.PriceDatabase
import studio.mialdea.gasoclaro.core.data.db.PriceDatabaseConstructor
import studio.mialdea.gasoclaro.core.data.db.StationDao
import studio.mialdea.gasoclaro.core.data.db.StationEntity
import studio.mialdea.gasoclaro.core.data.db.buildPriceDatabase
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult.Reason
import studio.mialdea.gasoclaro.core.domain.repository.StationsSnapshot
import studio.mialdea.gasoclaro.core.network.MinistryApi
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Runs against a real SQLite file, with only the network faked. */
class OfflineFirstStationRepositoryTest {
    private val folder: File = Files.createTempDirectory("prices").toFile()
    private var database = openDatabase()
    private var now = Instant.parse("2027-01-01T17:00:00Z")
    private var answer: String? = answerWith(station("1", diesel = "1,329"))

    @AfterTest
    fun tearDown() {
        database.close()
        folder.deleteRecursively()
    }

    @Test
    fun thereIsNothingUntilTheFirstRefresh() = runTest {
        assertNull(repository().observeStations().first())
    }

    @Test
    fun aRefreshSavesTheStationsWithTheMomentOfTheConsultation() = runTest {
        assertEquals(RefreshResult.Updated, repository().refresh())

        val expected = Station(
            id = StationId("1"),
            brand = "PLENERGY",
            address = "CALLE OCHO, 7",
            town = "Albal",
            location = GeoPoint(39.39, -0.40),
            // The fuels it does not sell are still missing, not free.
            prices = mapOf(Fuel.DIESEL to PricePerLitre(1329)),
        )
        assertEquals(StationsSnapshot(listOf(expected), now), repository().observeStations().first())
    }

    @Test
    fun thePricesSurviveClosingTheApp() = runTest {
        repository().refresh()
        val before = assertNotNull(repository().observeStations().first())

        database.close()
        database = openDatabase()

        assertEquals(before, repository().observeStations().first())
    }

    @Test
    fun newPricesReplaceTheOldOnesAndStationsThatCloseDisappear() = runTest {
        answer = answerWith(station("1", diesel = "1,329"), station("2", diesel = "1,399"))
        val repository = repository()
        repository.refresh()

        repository.observeStations().test {
            assertEquals(2, awaitItem()?.stations?.size)
            now += 1.hours
            answer = answerWith(station("2", diesel = "1,409"))
            repository.refresh()

            val updated = assertNotNull(awaitItem())
            assertEquals(now, updated.consultedAt)
            assertEquals(mapOf("2" to 1409), updated.dieselById())
        }
    }

    @Test
    fun aFailedRefreshDoesNotTouchTheSavedPrices() = runTest {
        repository().refresh()
        val before = repository().observeStations().first()
        now += 1.hours
        answer = null

        assertEquals(RefreshResult.Failed(Reason.SOURCE_UNAVAILABLE), repository().refresh())
        assertEquals(before, repository().observeStations().first())
    }

    @Test
    fun aWriteThatFailsHalfwayKeepsThePreviousPrices() = runTest {
        repository().refresh()
        val before = repository().observeStations().first()
        now += 1.hours
        val fullDisk = object : StationDao by database.stationDao() {
            override suspend fun replace(
                consultation: ConsultationEntity,
                stations: List<StationEntity>,
            ) {
                // A province that was never saved breaks the foreign key once the old rows are gone.
                database.stationDao().replace(consultation, stations.map { it.copy(provinceId = "unknown") })
            }
        }

        assertEquals(RefreshResult.Failed(Reason.NOT_SAVED), repository(fullDisk).refresh())
        assertEquals(before, repository().observeStations().first())
    }

    @Test
    fun aStationRepeatedInTheOfficialListIsKeptOnce() = runTest {
        answer = answerWith(station("1", diesel = "1,329"), station("1", diesel = "1,339"))

        assertEquals(RefreshResult.Updated, repository().refresh())
        assertEquals(mapOf("1" to 1339), repository().observeStations().first()?.dieselById())
    }

    private fun repository(dao: StationDao = database.stationDao()): OfflineFirstStationRepository {
        val engine = MockEngine { answer?.let { respond(it) } ?: respondError(HttpStatusCode.ServiceUnavailable) }
        val clock = object : Clock {
            override fun now() = this@OfflineFirstStationRepositoryTest.now
        }
        return OfflineFirstStationRepository(MinistryApi(engine), dao, clock)
    }

    private fun openDatabase(): PriceDatabase = Room.databaseBuilder<PriceDatabase>(
        name = File(folder, "prices.db").absolutePath,
        factory = { PriceDatabaseConstructor.initialize() },
    ).buildPriceDatabase(Dispatchers.IO)

    private fun StationsSnapshot.dieselById() =
        stations.associate { it.id.value to it.prices[Fuel.DIESEL]?.milliEuros }

    private fun answerWith(vararg stations: String) = """{"ListaEESSPrecio":[${stations.joinToString()}]}"""

    private fun station(id: String, diesel: String) =
        """{"IDEESS":"$id","Rótulo":"PLENERGY","Dirección":"CALLE OCHO, 7","Municipio":"Albal",
            "Latitud":"39,39","Longitud (WGS84)":"-0,40","Precio Gasoleo A":"$diesel"}"""
}
