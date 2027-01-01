package studio.mialdea.gasoclaro.core.domain.usecase

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId
import studio.mialdea.gasoclaro.core.domain.model.Vehicle

data class NearbyStation(
    val station: Station,
    val price: PricePerLitre,
    val distanceKm: Double,
    val refuelCost: Cents,
)

data class Recommendation(
    val reference: NearbyStation,
    val advice: Advice,
    /** Cheapest first, then closest. */
    val nearby: List<NearbyStation>,
)

sealed interface Advice {
    /** No other station saves enough to be worth the detour. */
    data object Stay : Advice

    data class Switch(val to: NearbyStation, val comparison: Comparison) : Advice
}

/**
 * Picks where to refuel. The baseline is the driver's usual station or, without one, the closest.
 * Returns null when no station within the radius sells the fuel.
 */
class RecommendStation(private val compare: CompareStations = CompareStations()) {
    operator fun invoke(
        stations: List<Station>,
        fuel: Fuel,
        origin: GeoPoint,
        vehicle: Vehicle = Vehicle.Typical,
        radiusKm: Double = DEFAULT_RADIUS_KM,
        usualStation: StationId? = null,
    ): Recommendation? {
        val offers = stations.mapNotNull { it.seenFrom(origin, fuel, vehicle) }
        val nearby = offers
            .filter { it.distanceKm <= radiusKm }
            .sortedWith(compareBy({ it.price }, { it.distanceKm }))
        // The usual station counts even when it is outside the radius.
        val reference = offers.firstOrNull { it.station.id == usualStation }
            ?: nearby.minByOrNull { it.distanceKm }
            ?: return null

        return Recommendation(reference, adviceFor(reference, nearby, vehicle), nearby)
    }

    private fun adviceFor(reference: NearbyStation, nearby: List<NearbyStation>, vehicle: Vehicle): Advice =
        nearby
            .filter { it.station.id != reference.station.id }
            .map { Advice.Switch(it, compare(reference.toOffer(), it.toOffer(), vehicle)) }
            .filter { it.comparison.verdict == Verdict.WORTH_IT }
            .maxByOrNull { it.comparison.netSaving }
            ?: Advice.Stay

    private fun Station.seenFrom(origin: GeoPoint, fuel: Fuel, vehicle: Vehicle): NearbyStation? {
        val price = prices[fuel] ?: return null
        return NearbyStation(this, price, origin.distanceKmTo(location), price.costOf(vehicle.refuelLitres))
    }

    private fun NearbyStation.toOffer() = StationOffer(price, distanceKm)

    companion object {
        const val DEFAULT_RADIUS_KM = 10.0
    }
}
