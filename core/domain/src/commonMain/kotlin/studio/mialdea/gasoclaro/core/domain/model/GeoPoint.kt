package studio.mialdea.gasoclaro.core.domain.model

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(val latitude: Double, val longitude: Double) {
    /** Straight-line distance (haversine). */
    fun distanceKmTo(other: GeoPoint): Double {
        val deltaLatitude = (other.latitude - latitude).toRadians()
        val deltaLongitude = (other.longitude - longitude).toRadians()
        val a = sin(deltaLatitude / 2).pow(2) +
            cos(latitude.toRadians()) * cos(other.latitude.toRadians()) * sin(deltaLongitude / 2).pow(2)
        return 2 * EARTH_RADIUS_KM * asin(min(1.0, sqrt(a)))
    }

    private fun Double.toRadians(): Double = this * PI / 180

    private companion object {
        const val EARTH_RADIUS_KM = 6371.0
    }
}
