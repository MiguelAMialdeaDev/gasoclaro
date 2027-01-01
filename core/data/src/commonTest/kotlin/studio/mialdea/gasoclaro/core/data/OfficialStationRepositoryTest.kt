package studio.mialdea.gasoclaro.core.data

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult
import studio.mialdea.gasoclaro.core.network.MinistryApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Clock
import kotlin.time.Instant

class OfficialStationRepositoryTest {
    private val now = Instant.parse("2027-01-01T17:00:00Z")
    private val clock = object : Clock {
        override fun now() = now
    }

    @Test
    fun stampsTheMomentOfTheConsultation() = runTest {
        val body = """{"ListaEESSPrecio":[{"IDEESS":"1","Latitud":"39,39","Longitud (WGS84)":"-0,40"}]}"""
        val repository = OfficialStationRepository(MinistryApi(MockEngine { respond(body) }), clock)

        assertEquals(now, assertIs<StationsResult.Success>(repository.fetchStations()).consultedAt)
    }

    @Test
    fun aServerErrorIsAnUnavailableSource() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }

        assertEquals(
            StationsResult.Failure(StationsResult.Reason.SOURCE_UNAVAILABLE),
            OfficialStationRepository(MinistryApi(engine), clock).fetchStations(),
        )
    }
}
