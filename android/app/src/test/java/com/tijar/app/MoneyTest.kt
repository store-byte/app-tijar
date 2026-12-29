package com.tijar.app

import com.tijar.app.core.money.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * Pure JVM unit tests for exact decimal monetary math.
 * Status: NOT YET EXECUTED in cloud web container (requires JDK/Gradle locally).
 */
class MoneyTest {

    @Test
    fun addition_avoidsBinaryFloatingPointError() {
        val a = Money.fromExactString("0.10")
        val b = Money.fromExactString("0.20")
        assertEquals("0.30", (a + b).toPlainExactString())
    }

    @Test
    fun subtraction_preservesPrecision() {
        val total = Money.fromExactString("150.75")
        val paid = Money.fromExactString("50.25")
        assertEquals("100.50", (total - paid).toPlainExactString())
    }

    @Test
    fun multiplication_preservesExactScale() {
        val unitPrice = Money.fromExactString("12.345")
        val quantity = BigDecimal("3")
        assertEquals("37.035", (unitPrice * quantity).toPlainExactString())
    }

    @Test
    fun negativeComparison_worksCorrectly() {
        val negative = Money.fromExactString("-0.01")
        assertTrue(negative.isNegative())
    }
}
