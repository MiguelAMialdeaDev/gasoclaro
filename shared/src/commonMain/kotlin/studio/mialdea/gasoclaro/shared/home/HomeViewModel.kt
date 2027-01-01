package studio.mialdea.gasoclaro.shared.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.repository.LocationProvider
import studio.mialdea.gasoclaro.core.domain.repository.StationRepository
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import kotlin.time.Instant

class HomeViewModel(
    private val stations: StationRepository,
    private val location: LocationProvider,
    private val recommend: RecommendStation,
    private val timeZone: TimeZone,
) : ViewModel() {
    private val mutableState = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = mutableState.asStateFlow()

    private var originPoint = VALENCIA_CENTRE
    private var lastGood: StationsResult.Success? = null
    private var lastError: StationsResult.Reason? = null
    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Refresh -> refresh()
            is HomeIntent.SelectFuel -> {
                mutableState.update { it.copy(fuel = intent.fuel) }
                render()
            }
            HomeIntent.UseDeviceLocation -> useDeviceLocation()
        }
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        mutableState.update {
            it.copy(isRefreshing = true, content = if (lastGood == null) HomeContent.Loading else it.content)
        }
        refreshJob = viewModelScope.launch {
            when (val result = stations.fetchStations()) {
                is StationsResult.Success -> {
                    lastGood = result
                    lastError = null
                }
                is StationsResult.Failure -> lastError = result.reason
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
        val snapshot = lastGood
            ?: return lastError?.let(HomeContent::Failed) ?: HomeContent.Loading
        val recommendation = recommend(snapshot.stations, state.fuel, originPoint, state.vehicle)
            ?: return HomeContent.NoStations
        return HomeContent.Ready(recommendation, snapshot.consultedAt.toClock(), lastError)
    }

    private fun Instant.toClock(): String = toLocalDateTime(timeZone).let {
        "${it.hour.twoDigits()}:${it.minute.twoDigits()}"
    }

    private fun Int.twoDigits(): String = toString().padStart(2, '0')

    private companion object {
        /** Starting point until the user shares their location. */
        val VALENCIA_CENTRE = GeoPoint(39.4699, -0.3763)
    }
}
