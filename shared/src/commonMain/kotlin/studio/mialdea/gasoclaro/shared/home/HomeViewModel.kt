package studio.mialdea.gasoclaro.shared.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.repository.LocationProvider
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsSnapshot
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class HomeViewModel(
    private val stations: StationRepository,
    private val location: LocationProvider,
    private val recommend: RecommendStation,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {
    private val mutableState = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = mutableState.asStateFlow()

    private var originPoint = VALENCIA_CENTRE
    private var saved: StationsSnapshot? = null
    private var lastError: RefreshResult.Reason? = null
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            stations.observeStations().collect {
                saved = it
                render()
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.ScreenShown -> refreshIfStale()
            HomeIntent.Refresh -> refresh()
            is HomeIntent.SelectFuel -> {
                mutableState.update { it.copy(fuel = intent.fuel) }
                render()
            }
            HomeIntent.UseDeviceLocation -> useDeviceLocation()
        }
    }

    private fun refreshIfStale() {
        viewModelScope.launch {
            val snapshot = stations.observeStations().first()
            // Outside the range also covers a clock that was moved back.
            val isFresh = snapshot != null && clock.now() - snapshot.consultedAt in Duration.ZERO..MAX_AGE
            if (!isFresh) refresh()
            // "Today" may have become "yesterday" while the app was in the background.
            render()
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        mutableState.update { it.copy(isRefreshing = true) }
        render()
        refreshJob = viewModelScope.launch {
            lastError = when (val result = stations.refresh()) {
                RefreshResult.Updated -> null
                is RefreshResult.Failed -> result.reason
            }
            mutableState.update { it.copy(isRefreshing = false) }
            render()
        }
    }

    private fun useDeviceLocation() {
        viewModelScope.launch {
            val point = location.currentLocation()
            if (point != null) originPoint = point
            mutableState.update {
                it.copy(
                    origin = if (point != null) Origin.DEVICE else it.origin,
                    isLocationUnavailable = point == null,
                )
            }
            render()
        }
    }

    private fun render() {
        mutableState.update { it.copy(content = contentFor(it)) }
    }

    private fun contentFor(state: HomeState): HomeContent {
        val error = lastError
        val snapshot = saved
            ?: return if (error == null || state.isRefreshing) HomeContent.Loading else HomeContent.Failed(error)
        val recommendation = recommend(snapshot.stations, state.fuel, originPoint, state.vehicle)
            ?: return HomeContent.NoStations
        return HomeContent.Ready(
            recommendation = recommendation,
            consultedAt = snapshot.consultedAt.toConsultedAt(clock.now(), timeZone),
            refreshError = error,
        )
    }

    private companion object {
        /** Starting point until the user shares their location. */
        val VALENCIA_CENTRE = GeoPoint(39.4699, -0.3763)

        /** Younger prices are not asked for again just because the app was reopened. */
        val MAX_AGE = 30.minutes
    }
}
