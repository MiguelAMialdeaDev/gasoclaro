package studio.mialdea.gasoclaro.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class GeoPointTest {
    private val valencia = GeoPoint(39.4699, -0.3763)
    private val madrid = GeoPoint(40.4168, -3.7038)

    @Test
    fun measuresAKnownDistance() = assertEquals(302.0, valencia.distanceKmTo(madrid), 2.0)

    @Test
    fun isSymmetric() = assertEquals(valencia.distanceKmTo(madrid), madrid.distanceKmTo(valencia), 1e-9)

    @Test
    fun isZeroForTheSamePoint() = assertEquals(0.0, valencia.distanceKmTo(valencia))
}
