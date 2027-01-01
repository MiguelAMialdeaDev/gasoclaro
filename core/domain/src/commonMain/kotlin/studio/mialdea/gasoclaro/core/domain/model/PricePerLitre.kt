package studio.mialdea.gasoclaro.core.domain.model

import kotlin.jvm.JvmInline
import kotlin.math.roundToLong

/** Fuel price in thousandths of a euro, the precision shown at the pump. Integer, so it never drifts. */
@JvmInline
value class PricePerLitre(val milliEuros: Int) : Comparable<PricePerLitre> {
    init {
        require(milliEuros > 0) { "A fuel price must be positive, was $milliEuros" }
    }

    fun costOf(litres: Double): Cents = Cents((milliEuros * litres / MILLI_EUROS_PER_CENT).roundToLong())

    override fun compareTo(other: PricePerLitre): Int = milliEuros.compareTo(other.milliEuros)

    private companion object {
        const val MILLI_EUROS_PER_CENT = 10.0
    }
}
