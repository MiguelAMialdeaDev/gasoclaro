package studio.mialdea.gasoclaro.core.domain.model

import kotlin.jvm.JvmInline

@JvmInline
value class StationId(val value: String)

enum class Fuel { DIESEL, GASOLINE_95, GASOLINE_98, LPG }

data class Station(
    val id: StationId,
    val brand: String,
    val address: String,
    val town: String,
    val location: GeoPoint,
    /** Only the fuels the station sells. A missing fuel is never a price of zero. */
    val prices: Map<Fuel, PricePerLitre>,
)
