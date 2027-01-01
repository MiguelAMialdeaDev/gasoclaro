package studio.mialdea.gasoclaro.core.domain.repository

import studio.mialdea.gasoclaro.core.domain.model.GeoPoint

fun interface LocationProvider {
    /** Null when the permission is missing, location is off or there is no recent fix. */
    suspend fun currentLocation(): GeoPoint?
}
