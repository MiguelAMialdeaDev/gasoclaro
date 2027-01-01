package studio.mialdea.gasoclaro

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId
import studio.mialdea.gasoclaro.core.domain.repository.RefreshResult.Reason
import studio.mialdea.gasoclaro.core.domain.usecase.RecommendStation
import studio.mialdea.gasoclaro.shared.home.ConsultedAt
import studio.mialdea.gasoclaro.shared.home.HomeContent
import studio.mialdea.gasoclaro.shared.home.HomeScreen
import studio.mialdea.gasoclaro.shared.home.HomeState
import studio.mialdea.gasoclaro.shared.home.Origin
import studio.mialdea.gasoclaro.shared.theme.GasoclaroTheme

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// A plain Application: the real one starts Koin, which a stateless screen does not need.
@Config(sdk = [36], application = Application::class, qualifiers = "es-w411dp-h891dp-xxhdpi")
class HomeScreenshotTest(private val case: Case) {
    data class Case(val name: String, val state: HomeState, val dark: Boolean = false, val fontScale: Float = 1f) {
        override fun toString() = name
    }

    @Test
    fun capture() {
        RuntimeEnvironment.setFontScale(case.fontScale)
        captureRoboImage("src/testDebug/screenshots/home_${case.name}.png") {
            GasoclaroTheme(darkTheme = case.dark) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    HomeScreen(state = case.state, onIntent = {}, onUseMyLocation = {})
                }
            }
        }
    }

    companion object {
        private val here = GeoPoint(39.3923, -0.4073)
        private val cheap = listOf(
            station("PLENERGY", "CALLE OCHO, 7", 39.390417, -0.406389, 1329),
            station("BALLENOIL", "CALLE UE3-SECTOR2.A3, 1", 39.389, -0.409583, 1329),
            station("LOWCOST24H", "AVENIDA PADRE CARLOS FERRIS, 11", 39.392111, -0.40775, 1399),
            station("GASOLWIN", "CALLE HORT DE MIRALLES, 4", 39.399778, -0.41975, 1459),
        )
        private val expensive = station("CEPSA", "AVENIDA PADRE CARLOS FERRIS, 109", 39.392333, -0.407306, 1699)

        private val switch = ready(cheap + expensive)
        private val stay = ready(cheap.filterNot { it.brand == "LOWCOST24H" })
        private val offline = switch.copy(
            content = (switch.content as HomeContent.Ready).copy(
                consultedAt = ConsultedAt.Yesterday("18:05"),
                refreshError = Reason.SOURCE_UNAVAILABLE,
            ),
        )

        private val savedDaysAgo = switch.copy(
            isRefreshing = true,
            content = (switch.content as HomeContent.Ready).copy(consultedAt = ConsultedAt.Earlier(30, 12, "18:05")),
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases() = listOf(
            Case("switch_light", switch),
            Case("switch_dark", switch, dark = true),
            Case("switch_font200", switch, fontScale = 2f),
            Case("stay_light", stay),
            Case("refresh_failed", offline),
            Case("saved_days_ago", savedDaysAgo),
            Case("loading", HomeState()),
            Case("failed", HomeState(content = HomeContent.Failed(Reason.NO_CONNECTION))),
            Case("no_stations", HomeState(fuel = Fuel.LPG, content = HomeContent.NoStations)),
        )

        private fun ready(stations: List<Station>): HomeState {
            val recommendation = checkNotNull(RecommendStation()(stations, Fuel.DIESEL, here))
            return HomeState(origin = Origin.DEVICE, content = HomeContent.Ready(recommendation, ConsultedAt.Today("18:05")))
        }

        private fun station(brand: String, address: String, latitude: Double, longitude: Double, diesel: Int) = Station(
            id = StationId(brand),
            brand = brand,
            address = address,
            town = "Albal",
            location = GeoPoint(latitude, longitude),
            prices = mapOf(Fuel.DIESEL to PricePerLitre(diesel)),
        )
    }
}
