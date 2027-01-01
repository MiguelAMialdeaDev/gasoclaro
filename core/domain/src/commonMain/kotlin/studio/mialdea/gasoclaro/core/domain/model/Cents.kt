package studio.mialdea.gasoclaro.core.domain.model

import kotlin.jvm.JvmInline

/** An amount of money in euro cents. Negative amounts are losses. */
@JvmInline
value class Cents(val value: Long) : Comparable<Cents> {
    operator fun plus(other: Cents): Cents = Cents(value + other.value)

    operator fun minus(other: Cents): Cents = Cents(value - other.value)

    operator fun unaryMinus(): Cents = Cents(-value)

    override fun compareTo(other: Cents): Int = value.compareTo(other.value)
}
