package studio.mialdea.gasoclaro.core.domain.usecase

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RecommendStationTest {
    private val origin = GeoPoint(39.47, -0.376)
    private val recommend = RecommendStation()

    @Test
    fun suggestsSwitchingWhenTheDetourPaysOff() {
        val result = assertNotNull(
            recommend(listOf(station("near", 1.0, 1699), station("cheap", 2.0, 1329)), Fuel.DIESEL, origin),
        )

        assertEquals(StationId("near"), result.reference.station.id)
        assertEquals(StationId("cheap"), assertIs<Advice.Switch>(result.advice).to.station.id)
    }

    @Test
    fun staysWhenAnotherStationHasTheSamePrice() {
        val result = assertNotNull(
            recommend(listOf(station("near", 1.0, 1329), station("other", 1.3, 1329)), Fuel.DIESEL, origin),
        )

        assertEquals(Advice.Stay, result.advice)
    }

    @Test
    fun staysWhenTheSavingIsTooSmallToMatter() {
        // Two cents per litre, a few hundred metres away: under 50 cents once the detour is paid.
        val result = assertNotNull(
            recommend(listOf(station("usual", 1.0, 1349), station("rival", 2.5, 1329)), Fuel.DIESEL, origin),
        )

        assertEquals(Advice.Stay, result.advice)
    }

    @Test
    fun theUsualStationIsTheBaselineEvenOutsideTheRadius() {
        val stations = listOf(station("near", 1.0, 1400), station("usual", 15.0, 1329))

        val result = assertNotNull(recommend(stations, Fuel.DIESEL, origin, usualStation = StationId("usual")))

        assertEquals(StationId("usual"), result.reference.station.id)
        assertEquals(listOf("near"), result.nearby.map { it.station.id.value })
    }

    @Test
    fun sortsByPriceAndThenByDistance() {
        val stations = listOf(station("a", 3.0, 1329), station("b", 1.0, 1500), station("c", 2.0, 1329))

        val result = assertNotNull(recommend(stations, Fuel.DIESEL, origin))

        assertEquals(listOf("c", "a", "b"), result.nearby.map { it.station.id.value })
    }

    @Test
    fun ignoresStationsThatDoNotSellTheFuel() {
        assertNull(recommend(listOf(station("near", 1.0, 1329)), Fuel.LPG, origin))
    }

    @Test
    fun returnsNothingWhenEveryStationIsTooFar() {
        assertNull(recommend(listOf(station("far", 40.0, 1329)), Fuel.DIESEL, origin))
    }

    @Test
    fun computesTheCostOfARefuel() {
        val result = assertNotNull(recommend(listOf(station("near", 1.0, 1329)), Fuel.DIESEL, origin))

        assertEquals(Cents(5316), result.reference.refuelCost)
    }

    private fun station(id: String, kmNorth: Double, diesel: Int) = Station(
        id = StationId(id),
        brand = id,
        address = "",
        town = "",
        location = GeoPoint(origin.latitude + kmNorth / KM_PER_DEGREE, origin.longitude),
        prices = mapOf(Fuel.DIESEL to PricePerLitre(diesel)),
    )

    private companion object {
        const val KM_PER_DEGREE = 111.195
    }
}
