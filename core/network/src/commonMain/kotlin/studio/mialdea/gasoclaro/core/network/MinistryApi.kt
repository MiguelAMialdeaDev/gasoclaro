package studio.mialdea.gasoclaro.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import studio.mialdea.gasoclaro.core.domain.model.Station

sealed interface ApiResult {
    data class Success(val stations: List<Station>) : ApiResult

    enum class Error : ApiResult { NO_CONNECTION, UNAVAILABLE, UNREADABLE }
}

/**
 * Official fuel prices of a province, from the Spanish Ministry for the Ecological Transition.
 *
 * The service moved hosts during 2026 and the old one still answers now and then, so each host is
 * tried in order. When all fail, the error of the preferred host is the one reported.
 */
class MinistryApi(
    engine: HttpClientEngine,
    private val hosts: List<String> = DEFAULT_HOSTS,
) {
    private val client = HttpClient(engine) {
        install(HttpTimeout) {
            requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
            connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        }
    }
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun stationsIn(provinceId: String): ApiResult {
        var firstError: ApiResult.Error? = null
        for (host in hosts) {
            when (val result = request(host, provinceId)) {
                is ApiResult.Success -> return result
                is ApiResult.Error -> if (firstError == null) firstError = result
            }
        }
        return firstError ?: ApiResult.Error.UNAVAILABLE
    }

    private suspend fun request(host: String, provinceId: String): ApiResult = try {
        val response = client.get("https://$host/$PATH/$provinceId") { accept(ContentType.Application.Json) }
        if (response.status.isSuccess()) parse(response.bodyAsText()) else ApiResult.Error.UNAVAILABLE
    } catch (_: HttpRequestTimeoutException) {
        ApiResult.Error.UNAVAILABLE
    } catch (_: IOException) {
        ApiResult.Error.NO_CONNECTION
    }

    private fun parse(body: String): ApiResult = try {
        val stations = json.decodeFromString<StationsResponse>(body).stations.mapNotNull { it.toDomainOrNull() }
        // Every province has stations: an empty list is a broken answer, not an empty province.
        if (stations.isEmpty()) ApiResult.Error.UNREADABLE else ApiResult.Success(stations)
    } catch (_: SerializationException) {
        ApiResult.Error.UNREADABLE
    }

    private companion object {
        val DEFAULT_HOSTS = listOf("energia.serviciosmin.gob.es", "sedeaplicaciones.minetur.gob.es")
        const val PATH = "ServiciosRESTCarburantes/PreciosCarburantes/EstacionesTerrestres/FiltroProvincia"
        const val REQUEST_TIMEOUT_MILLIS = 20_000L
        const val CONNECT_TIMEOUT_MILLIS = 8_000L
    }
}
