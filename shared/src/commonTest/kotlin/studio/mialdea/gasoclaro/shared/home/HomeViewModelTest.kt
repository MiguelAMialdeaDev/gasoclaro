package studio.mialdea.gasoclaro.shared.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId
import studio.mialdea.gasoclaro.core.domain.repository.LocationProvider
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult.Reason
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val repository = FakeRepository(success())
    private var devicePoint: GeoPoint? = null

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsLoadingAndThenShowsThePricesWithTheirTime() = runTest {
        val viewModel = viewModel()
        assertEquals(HomeContent.Loading, viewModel.state.value.content)

        advanceUntilIdle()

        assertEquals("18:05", assertIs<HomeContent.Ready>(viewModel.state.value.content).consultedAt)
    }

    @Test
    fun aFailedFirstLoadExplainsWhy() = runTest {
        repository.result = StationsResult.Failure(Reason.NO_CONNECTION)
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(HomeContent.Failed(Reason.NO_CONNECTION), viewModel.state.value.content)
    }

    @Test
    fun aFailedRefreshKeepsTheLastGoodPrices() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        repository.result = StationsResult.Failure(Reason.SOURCE_UNAVAILABLE)

        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()

        val content = assertIs<HomeContent.Ready>(viewModel.state.value.content)
        assertEquals(Reason.SOURCE_UNAVAILABLE, content.refreshError)
        assertEquals("18:05", content.consultedAt)
    }

    @Test
    fun aGoodRefreshClearsTheError() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        repository.result = StationsResult.Failure(Reason.SOURCE_UNAVAILABLE)
        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()
        repository.result = success()

        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()

        assertNull(assertIs<HomeContent.Ready>(viewModel.state.value.content).refreshError)
    }

    @Test
    fun tappingRefreshTwiceAsksOnlyOnce() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(HomeIntent.Refresh)
        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()

        assertEquals(1, repository.calls)
    }

    @Test
    fun changingFuelDoesNotAskTheNetworkAgain() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.SelectFuel(Fuel.LPG))
        advanceUntilIdle()

        assertEquals(HomeContent.NoStations, viewModel.state.value.content)
        assertEquals(1, repository.calls)
    }

    @Test
    fun usesTheDeviceLocationWhenThereIsOne() = runTest {
        devicePoint = GeoPoint(39.39, -0.40)
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.UseDeviceLocation)
        advanceUntilIdle()

        val content = assertIs<HomeContent.Ready>(viewModel.state.value.content)
        assertEquals(Origin.DEVICE, viewModel.state.value.origin)
        assertEquals("albal", content.recommendation.reference.station.id.value)
    }

    @Test
    fun withoutALocationItKeepsTheStartingPointAndSaysSo() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.UseDeviceLocation)
        advanceUntilIdle()

        assertEquals(Origin.VALENCIA, viewModel.state.value.origin)
        assertTrue(viewModel.state.value.isLocationUnavailable)
    }

    private fun viewModel() =
        HomeViewModel(repository, LocationProvider { devicePoint }, RecommendStation(), TimeZone.of("UTC+1"))

    private fun success() = StationsResult.Success(
        stations = listOf(
            station("valencia", GeoPoint(39.47, -0.376)),
            station("albal", GeoPoint(39.391, -0.401)),
        ),
        consultedAt = Instant.parse("2027-01-01T17:05:00Z"),
    )

    private fun station(id: String, point: GeoPoint) =
        Station(StationId(id), id, "", "", point, mapOf(Fuel.DIESEL to PricePerLitre(1329)))

    private class FakeRepository(var result: StationsResult) : StationRepository {
        var calls = 0

        override suspend fun fetchStations(): StationsResult {
            calls++
            return result
        }
    }
}
