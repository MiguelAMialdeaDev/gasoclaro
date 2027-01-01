package studio.mialdea.gasoclaro.shared.format

import studio.mialdea.gasoclaro.core.domain.model.Cents
import studio.mialdea.gasoclaro.core.domain.model.PricePerLitre
import kotlin.math.absoluteValue
import kotlin.math.roundToLong

/** Number formatting without platform locales: the separator is a translated string resource. */
class NumberFormatter(private val decimalSeparator: String) {
    fun price(price: PricePerLitre): String = fixed(price.milliEuros.toLong(), decimals = 3)

    /** Always positive: the sentence around it says whether it is a saving or a loss. */
    fun money(amount: Cents): String = fixed(amount.value.absoluteValue, decimals = 2)

    /** One decimal, dropped when it is zero: "40", "6,5". */
    fun short(value: Double): String {
        val tenths = (value * 10).roundToLong()
        return if (tenths % 10 == 0L) (tenths / 10).toString() else fixed(tenths, decimals = 1)
    }

    private fun fixed(scaled: Long, decimals: Int): String {
        val digits = scaled.toString().padStart(decimals + 1, '0')
        return digits.dropLast(decimals) + decimalSeparator + digits.takeLast(decimals)
    }
}
