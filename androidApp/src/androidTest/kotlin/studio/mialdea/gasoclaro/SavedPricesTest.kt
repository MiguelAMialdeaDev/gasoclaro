package studio.mialdea.gasoclaro

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.GlobalContext
import studio.mialdea.gasoclaro.core.data.db.ConsultationEntity
import studio.mialdea.gasoclaro.core.data.db.PriceDatabase
import studio.mialdea.gasoclaro.core.data.db.StationEntity

/** The whole app on a real Android: its dependencies, its own SQLite and the first screen. */
class SavedPricesTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun opensWithTheSavedPrices() {
        savePricesConsultedNow()

        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitUntil(timeoutMillis = 20_000) {
                compose.onAllNodes(hasText(STATION, substring = true)).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    /** They are recent, so the app shows them without asking the network. */
    private fun savePricesConsultedNow() = runBlocking {
        GlobalContext.get().get<PriceDatabase>().stationDao().replace(
            consultation = ConsultationEntity(provinceId = "46", consultedAtMillis = System.currentTimeMillis()),
            stations = listOf(
                StationEntity(
                    id = "1",
                    provinceId = "46",
                    brand = STATION,
                    address = "",
                    town = "València",
                    latitude = 39.47,
                    longitude = -0.376,
                    diesel = 1329,
                    gasoline95 = null,
                    gasoline98 = null,
                    lpg = null,
                ),
            ),
        )
    }

    private companion object {
        const val STATION = "TEST STATION"
    }
}
