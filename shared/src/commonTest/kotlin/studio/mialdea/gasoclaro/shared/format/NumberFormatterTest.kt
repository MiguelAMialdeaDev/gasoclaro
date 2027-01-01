package studio.mialdea.gasoclaro.shared.format

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import kotlin.test.Test
import kotlin.test.assertEquals

class NumberFormatterTest {
    private val spanish = NumberFormatter(",")

    @Test
    fun pricesKeepThreeDecimals() = assertEquals("1,300", spanish.price(PricePerLitre(1300)))

    @Test
    fun moneyKeepsTwoDecimals() = assertEquals("59,81", spanish.money(Cents(5981)))

    @Test
    fun amountsUnderOneEuroKeepTheZero() = assertEquals("0,05", spanish.money(Cents(-5)))

    @Test
    fun shortNumbersDropAZeroDecimal() {
        assertEquals("40", spanish.short(40.0))
        assertEquals("6,5", spanish.short(6.5))
        assertEquals("0,3", spanish.short(0.34))
    }
}
