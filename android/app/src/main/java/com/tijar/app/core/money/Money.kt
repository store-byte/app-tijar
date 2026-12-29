package com.tijar.app.core.money

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Exact decimal representation for Moroccan Dirham (MAD) monetary amounts.
 * Avoids Double/Float binary rounding errors entirely.
 *
 * Stored database values must never be silently rounded on write;
 * display formatting applies standard 2-decimal presentation only when rendering.
 */
@JvmInline
value class Money private constructor(val amount: BigDecimal) : Comparable<Money> {

    operator fun plus(other: Money): Money = Money(amount.add(other.amount))

    operator fun minus(other: Money): Money = Money(amount.subtract(other.amount))

    operator fun times(quantity: BigDecimal): Money = Money(amount.multiply(quantity))

    override fun compareTo(other: Money): Int = amount.compareTo(other.amount)

    fun isNegative(): Boolean = amount.signum() < 0

    fun isZero(): Boolean = amount.signum() == 0

    fun toPlainExactString(): String = amount.toPlainString()

    fun formatDisplay(currencyLabel: String): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ' '
            decimalSeparator = '.'
        }
        val formatted = DecimalFormat("#,##0.00", symbols)
            .apply { roundingMode = RoundingMode.HALF_UP }
            .format(amount)
        return "$formatted $currencyLabel"
    }

    companion object {
        val ZERO: Money = Money(BigDecimal.ZERO)

        fun fromExactString(raw: String): Money = Money(BigDecimal(raw.trim()))

        fun fromBigDecimal(value: BigDecimal): Money = Money(value)
    }
}
