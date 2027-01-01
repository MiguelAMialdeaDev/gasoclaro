package studio.mialdea.gasoclaro.core.data.db

import studio.mialdea.gasoclaro.core.domain.model.Fuel
import studio.mialdea.gasoclaro.core.domain.model.GeoPoint
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import studio.mialdea.gasoclaro.core.domain.model.Station
import studio.mialdea.gasoclaro.core.domain.model.StationId

internal fun Station.toEntity(provinceId: String) = StationEntity(
    id = id.value,
    provinceId = provinceId,
    brand = brand,
    address = address,
    town = town,
    latitude = location.latitude,
    longitude = location.longitude,
    diesel = prices[Fuel.DIESEL]?.milliEuros,
    gasoline95 = prices[Fuel.GASOLINE_95]?.milliEuros,
    gasoline98 = prices[Fuel.GASOLINE_98]?.milliEuros,
    lpg = prices[Fuel.LPG]?.milliEuros,
)

internal fun StationEntity.toDomain() = Station(
    id = StationId(id),
    brand = brand,
    address = address,
    town = town,
    location = GeoPoint(latitude, longitude),
    prices = buildMap {
        diesel?.let { put(Fuel.DIESEL, PricePerLitre(it)) }
        gasoline95?.let { put(Fuel.GASOLINE_95, PricePerLitre(it)) }
        gasoline98?.let { put(Fuel.GASOLINE_98, PricePerLitre(it)) }
        lpg?.let { put(Fuel.LPG, PricePerLitre(it)) }
    },
)
