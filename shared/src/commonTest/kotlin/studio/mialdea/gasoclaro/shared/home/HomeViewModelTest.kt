package studio.mialdea.gasoclaro.shared.home

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult.Reason
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsSnapshot
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val repository = FakeRepository()
    private var now = Instant.parse("2027-01-01T17:05:00Z")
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

        assertEquals(ConsultedAt.Today("18:05"), viewModel.ready().consultedAt)
    }

    @Test
    fun aFailedFirstLoadExplainsWhy() = runTest {
        repository.result = RefreshResult.Failed(Reason.NO_CONNECTION)
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(HomeContent.Failed(Reason.NO_CONNECTION), viewModel.state.value.content)
    }

    @Test
    fun aFailedRefreshKeepsTheLastGoodPrices() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        repository.result = RefreshResult.Failed(Reason.SOURCE_UNAVAILABLE)

        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()

        assertEquals(Reason.SOURCE_UNAVAILABLE, viewModel.ready().refreshError)
        assertEquals(ConsultedAt.Today("18:05"), viewModel.ready().consultedAt)
    }

    @Test
    fun aGoodRefreshClearsTheError() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        repository.result = RefreshResult.Failed(Reason.SOURCE_UNAVAILABLE)
        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()
        repository.result = RefreshResult.Updated

        viewModel.onIntent(HomeIntent.Refresh)
        advanceUntilIdle()

        assertNull(viewModel.ready().refreshError)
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

        assertEquals(Origin.DEVICE, viewModel.state.value.origin)
        assertEquals("albal", viewModel.ready().recommendation.reference.station.id.value)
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

    @Test
    fun savedPricesAreShownWhileItAsksForNewOnes() = runTest {
        repository.saved.value = snapshot()
        now += 2.days
        val viewModel = viewModel()
        repository.answer = CompletableDeferred()
        advanceUntilIdle()

        assertEquals(ConsultedAt.Earlier(day = 1, month = 1, time = "18:05"), viewModel.ready().consultedAt)
        assertTrue(viewModel.state.value.isRefreshing)

        repository.answer?.complete(Unit)
        advanceUntilIdle()

        assertEquals(ConsultedAt.Today("18:05"), viewModel.ready().consultedAt)
        assertFalse(viewModel.state.value.isRefreshing)
    }

    @Test
    fun savedPricesAreShownWithoutAConnection() = runTest {
        repository.saved.value = snapshot()
        repository.result = RefreshResult.Failed(Reason.NO_CONNECTION)
        now += 1.days
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(ConsultedAt.Yesterday("18:05"), viewModel.ready().consultedAt)
        assertEquals(Reason.NO_CONNECTION, viewModel.ready().refreshError)
    }

    @Test
    fun reopeningSoonDoesNotAskAgain() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        now += 30.minutes
        viewModel.onIntent(HomeIntent.ScreenShown)
        advanceUntilIdle()
        assertEquals(1, repository.calls)

        now += 1.minutes
        viewModel.onIntent(HomeIntent.ScreenShown)
        advanceUntilIdle()
        assertEquals(2, repository.calls)
    }

    @Test
    fun aClockMovedBackCountsAsStale() = runTest {
        repository.saved.value = snapshot()
        now -= 1.days
        viewModel()
        advanceUntilIdle()

        assertEquals(1, repository.calls)
    }

    @Test
    fun retryingAfterAFailureShowsThatItIsLoading() = runTest {
        repository.result = RefreshResult.Failed(Reason.NO_CONNECTION)
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onIntent(HomeIntent.Refresh)

        assertEquals(HomeContent.Loading, viewModel.state.value.content)
    }

    /** As the app does it: the screen is shown right after it is created. */
    private fun viewModel(): HomeViewModel {
        val clock = object : Clock {
            override fun now() = this@HomeViewModelTest.now
        }
        return HomeViewModel(repository, { devicePoint }, RecommendStation(), clock, TimeZone.of("UTC+1"))
            .apply { onIntent(HomeIntent.ScreenShown) }
    }

    private fun HomeViewModel.ready() = assertIs<HomeContent.Ready>(state.value.content)

    private fun snapshot() = StationsSnapshot(
        stations = listOf(
            station("valencia", GeoPoint(39.47, -0.376)),
            station("albal", GeoPoint(39.391, -0.401)),
        ),
        consultedAt = now,
    )

    private fun station(id: String, point: GeoPoint) =
        Station(StationId(id), id, "", "", point, mapOf(Fuel.DIESEL to PricePerLitre(1329)))

    private inner class FakeRepository : StationRepository {
        val saved = MutableStateFlow<StationsSnapshot?>(null)
        var result: RefreshResult = RefreshResult.Updated
        /** When set, the answer waits for it. */
        var answer: CompletableDeferred<Unit>? = null
        var calls = 0

        override fun observeStations() = saved

        override suspend fun refresh(): RefreshResult {
            calls++
            answer?.await()
            if (result == RefreshResult.Updated) saved.value = snapshot()
            return result
        }
    }
}
