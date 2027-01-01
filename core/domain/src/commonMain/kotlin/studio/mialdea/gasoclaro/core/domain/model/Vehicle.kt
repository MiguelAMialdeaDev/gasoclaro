package studio.mialdea.gasoclaro.core.domain.model

/** What we need to know about a car to turn a price per litre into the cost of a trip to the pump. */
data class Vehicle(val refuelLitres: Double, val litresPer100Km: Double) {
    init {
        require(refuelLitres > 0) { "Refuel litres must be positive, was $refuelLitres" }
        require(litresPer100Km > 0) { "Consumption must be positive, was $litresPer100Km" }
    }

    companion object {
        /** Used until the user describes their own car. */
        val Typical = Vehicle(refuelLitres = 40.0, litresPer100Km = 6.5)
    }
}
