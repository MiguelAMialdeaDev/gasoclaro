package studio.mialdea.gasoclaro.core.domain.usecase

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Vehicle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CompareStationsTest {
    private val car = Vehicle(refuelLitres = 40.0, litresPer100Km = 6.5)

    @Test
    fun aShortDetourToACheaperStationIsWorthIt() {
        val result = CompareStations()(offer(1559, 1.0), offer(1489, 3.0), car)

        assertEquals(5.2, result.extraKm, 0.001)
        assertEquals(Cents(280), result.priceSaving)
        assertEquals(Cents(50), result.detourCost)
        assertEquals(Cents(230), result.netSaving)
        assertEquals(Verdict.WORTH_IT, result.verdict)
    }

    @Test
    fun aLongDetourEatsTheSaving() {
        val result = CompareStations()(offer(1559, 1.0), offer(1539, 7.0), car)

        assertEquals(Cents(-76), result.netSaving)
        assertEquals(Verdict.NOT_WORTH_IT, result.verdict)
    }

    @Test
    fun theSamePriceOnlyCostsTheDetour() {
        val result = CompareStations()(offer(1500, 1.0), offer(1500, 1.2), car)

        assertEquals(Cents(-5), result.netSaving)
        assertEquals(Verdict.SAME, result.verdict)
    }

    @Test
    fun aCloserStationTurnsTheDetourIntoASaving() {
        val result = CompareStations()(offer(1500, 5.0), offer(1500, 1.0), car)

        assertEquals(Cents(101), result.netSaving)
        assertEquals(Verdict.WORTH_IT, result.verdict)
    }

    @Test
    fun aSavingUnderTheDriversMinimumIsReportedAsSuch() {
        val result = CompareStations(Cents(300))(offer(1559, 1.0), offer(1489, 3.0), car)

        assertEquals(Verdict.BELOW_MINIMUM, result.verdict)
    }

    @Test
    fun exactlyTheMinimumIsWorthIt() {
        val result = CompareStations(Cents(280))(offer(1559, 1.0), offer(1489, 1.0), car)

        assertEquals(Verdict.WORTH_IT, result.verdict)
    }

    @Test
    fun theMinimumCannotBeBelowTheIndifferenceBand() {
        assertFailsWith<IllegalArgumentException> { CompareStations(Cents(10)) }
    }

    private fun offer(milliEuros: Int, distanceKm: Double) = StationOffer(PricePerLitre(milliEuros), distanceKm)
}
