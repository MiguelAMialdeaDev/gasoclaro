package studio.mialdea.gasoclaro.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PriceParsingTest {
    @Test
    fun readsSpanishDecimals() = assertEquals(1329, "1,329".toPriceOrNull()?.milliEuros)

    @Test
    fun padsMissingDecimals() = assertEquals(1500, "1,5".toPriceOrNull()?.milliEuros)

    @Test
    fun acceptsWholeEuros() = assertEquals(2000, "2".toPriceOrNull()?.milliEuros)

    @Test
    fun blankMeansNotSold() = assertNull("".toPriceOrNull())

    @Test
    fun zeroIsNotAPrice() = assertNull("0,000".toPriceOrNull())

    @Test
    fun rejectsGarbage() = listOf("abc", "-1,2", "1,2,3", ",").forEach { assertNull(it.toPriceOrNull(), it) }
}
