package studio.mialdea.gasoclaro.shared.home

import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.Vehicle
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult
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

    /** There are no saved prices and the consultation failed. */
    data class Failed(val reason: RefreshResult.Reason) : HomeContent

    data object NoStations : HomeContent

    data class Ready(
        val recommendation: Recommendation,
        val consultedAt: ConsultedAt,
        /** Set when the last refresh failed and these prices are the previous ones. */
        val refreshError: RefreshResult.Reason? = null,
    ) : HomeContent
}

sealed interface HomeIntent {
    /** Sent every time the screen comes to the foreground. */
    data object ScreenShown : HomeIntent

    data object Refresh : HomeIntent

    data class SelectFuel(val fuel: Fuel) : HomeIntent

    /** Sent once the system permission dialog has been answered, whatever the answer. */
    data object UseDeviceLocation : HomeIntent
}
