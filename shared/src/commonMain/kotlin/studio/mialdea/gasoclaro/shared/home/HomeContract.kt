package studio.mialdea.gasoclaro.shared.home

import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.Vehicle
import studio.mialdea.gasoclaro.core.domain.repository.StationsResult
import studio.mialdea.gasoclaro.core.domain.usecase.Recommendation

data class HomeState(
    val fuel: Fuel = Fuel.DIESEL,
    val origin: Origin = Origin.VALENCIA,
    val vehicle: Vehicle = Vehicle.Typical,
    val content: HomeContent = HomeContent.Loading,
    val isRefreshing: Boolean = false,
    val isLocationUnavailable: Boolean = false,
)

enum class Origin { VALENCIA, DEVICE }

sealed interface HomeContent {
    data object Loading : HomeContent

    /** Nothing to show: the first load failed. */
    data class Failed(val reason: StationsResult.Reason) : HomeContent

    data object NoStations : HomeContent

    data class Ready(
        val recommendation: Recommendation,
        /** Local time, already as "18:05". */
        val consultedAt: String,
        /** Set when the last refresh failed and these prices are the previous ones. */
        val refreshError: StationsResult.Reason? = null,
    ) : HomeContent
}

sealed interface HomeIntent {
    data object Refresh : HomeIntent

    data class SelectFuel(val fuel: Fuel) : HomeIntent

    /** Sent once the system permission dialog has been answered, whatever the answer. */
    data object UseDeviceLocation : HomeIntent
}
