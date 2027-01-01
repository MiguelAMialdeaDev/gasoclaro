package studio.mialdea.gasoclaro.core.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

class MinistryApiTest {
    @Test
    fun readsARealAnswer() = runTest {
        val result = assertIs<ApiResult.Success>(api { respond(ALBAL_RESPONSE) }.stationsIn("46"))

        val plenergy = result.stations.single { it.brand == "PLENERGY" }
        assertEquals(1329, plenergy.prices[Fuel.DIESEL]?.milliEuros)
        assertEquals("Albal", plenergy.town)
    }

    @Test
    fun aFuelThatIsNotSoldHasNoPrice() = runTest {
        val result = assertIs<ApiResult.Success>(api { respond(ALBAL_RESPONSE) }.stationsIn("46"))

        val cooperative = result.stations.single { it.brand.startsWith("AGRÍCOLA") }
        assertFalse(Fuel.DIESEL in cooperative.prices)
    }

    @Test
    fun leavesOutStationsClosedToThePublic() = runTest {
        val body = ALBAL_RESPONSE.replace("\"Tipo Venta\": \"P\"", "\"Tipo Venta\": \"R\"")

        assertEquals(ApiResult.Error.UNREADABLE, api { respond(body) }.stationsIn("46"))
    }

    @Test
    fun fallsBackToTheSecondHost() = runTest {
        val visited = mutableListOf<String>()
        val engine = MockEngine { request ->
            visited += request.url.host
            if (request.url.host == "first") respondError(HttpStatusCode.ServiceUnavailable) else respond(ALBAL_RESPONSE)
        }

        assertIs<ApiResult.Success>(MinistryApi(engine, listOf("first", "second")).stationsIn("46"))
        assertEquals(listOf("first", "second"), visited)
    }

    @Test
    fun reportsTheErrorOfThePreferredHost() = runTest {
        val engine = MockEngine { request ->
            if (request.url.host == "first") throw IOException("offline") else respondError(HttpStatusCode.NotFound)
        }

        assertEquals(ApiResult.Error.NO_CONNECTION, MinistryApi(engine, listOf("first", "second")).stationsIn("46"))
    }

    @Test
    fun aTruncatedAnswerIsUnreadable() = runTest {
        val body = ALBAL_RESPONSE.take(ALBAL_RESPONSE.length / 2)

        assertEquals(ApiResult.Error.UNREADABLE, api { respond(body) }.stationsIn("46"))
    }

    private fun api(handler: io.ktor.client.engine.mock.MockRequestHandler) =
        MinistryApi(MockEngine(handler), listOf("host"))
}
