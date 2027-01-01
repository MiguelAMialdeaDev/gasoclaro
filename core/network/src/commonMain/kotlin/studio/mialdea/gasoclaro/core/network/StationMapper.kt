package studio.mialdea.gasoclaro.core.network

import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId

private const val RESTRICTED_SALE = "R"
private const val PRICE_DECIMALS = 3

/** Null when the station is not open to everyone or cannot be placed on a map. */
internal fun StationDto.toDomainOrNull(): Station? {
    if (id.isBlank() || saleType.trim().equals(RESTRICTED_SALE, ignoreCase = true)) return null
    val location = GeoPoint(
        latitude = latitude.toCoordinateOrNull() ?: return null,
        longitude = longitude.toCoordinateOrNull() ?: return null,
    )
    return Station(
        id = StationId(id),
        brand = brand.trim(),
        address = address.trim(),
        town = town.trim(),
        location = location,
        prices = listOf(
            Fuel.DIESEL to diesel,
            Fuel.GASOLINE_95 to gasoline95,
            Fuel.GASOLINE_98 to gasoline98,
            Fuel.LPG to lpg,
        ).mapNotNull { (fuel, text) -> text.toPriceOrNull()?.let { fuel to it } }.toMap(),
    )
}

private fun String.toCoordinateOrNull(): Double? = trim().replace(',', '.').toDoubleOrNull()

/** Parses "1,329" digit by digit: going through Double could turn 1.329 into 1328 thousandths. */
internal fun String.toPriceOrNull(): PricePerLitre? {
    val parts = trim().split(',', '.')
    if (parts.size > 2 || parts.any { part -> part.any { !it.isDigit() } }) return null
    val euros = parts[0].toIntOrNull() ?: return null
    val decimals = parts.getOrElse(1) { "" }.padEnd(PRICE_DECIMALS, '0').take(PRICE_DECIMALS).toInt()
    val milliEuros = euros * 1000 + decimals
    return if (milliEuros > 0) PricePerLitre(milliEuros) else null
}
