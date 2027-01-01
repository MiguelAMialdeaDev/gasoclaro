package studio.mialdea.gasoclaro.core.domain.usecase

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Vehicle
import kotlin.math.roundToLong

/** A station seen from where the driver is: its price and its straight-line distance. */
data class StationOffer(val price: PricePerLitre, val distanceKm: Double)

data class Comparison(
    val extraKm: Double,
    val priceSaving: Cents,
    val detourCost: Cents,
    val verdict: Verdict,
) {
    /** Built from the rounded parts so the breakdown on screen always adds up. */
    val netSaving: Cents get() = priceSaving - detourCost
}

enum class Verdict { WORTH_IT, BELOW_MINIMUM, SAME, NOT_WORTH_IT }

/**
 * Answers "is it worth driving to [candidate] instead of [reference]?" for a round trip.
 *
 * Distances are straight lines, so they are stretched by [ROAD_FACTOR] to approximate real roads.
 */
class CompareStations(private val minimumSaving: Cents = DEFAULT_MINIMUM_SAVING) {
    init {
        require(minimumSaving >= INDIFFERENCE) { "The minimum saving cannot be below $INDIFFERENCE" }
    }

    operator fun invoke(reference: StationOffer, candidate: StationOffer, vehicle: Vehicle): Comparison {
        val extraKm = ROUND_TRIP * ROAD_FACTOR * (candidate.distanceKm - reference.distanceKm)
        val priceDifference = reference.price.milliEuros - candidate.price.milliEuros
        val priceSaving = Cents((priceDifference * vehicle.refuelLitres / MILLI_EUROS_PER_CENT).roundToLong())
        val detourLitres = extraKm * vehicle.litresPer100Km / KM_PER_CONSUMPTION_UNIT
        val detourCost = candidate.price.costOf(detourLitres)
        return Comparison(extraKm, priceSaving, detourCost, verdictFor(priceSaving - detourCost))
    }

    private fun verdictFor(netSaving: Cents): Verdict = when {
        netSaving >= minimumSaving -> Verdict.WORTH_IT
        netSaving >= INDIFFERENCE -> Verdict.BELOW_MINIMUM
        netSaving >= -INDIFFERENCE -> Verdict.SAME
        else -> Verdict.NOT_WORTH_IT
    }

    companion object {
        const val ROAD_FACTOR = 1.3
        val INDIFFERENCE = Cents(50)
        val DEFAULT_MINIMUM_SAVING = INDIFFERENCE
        private const val ROUND_TRIP = 2
        private const val MILLI_EUROS_PER_CENT = 10.0
        private const val KM_PER_CONSUMPTION_UNIT = 100.0
    }
}
