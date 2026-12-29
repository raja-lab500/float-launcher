package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorTest {
    private fun eval(s: String) = Calculator.evaluate(s)

    private fun errorOf(s: String): String {
        try {
            Calculator.evaluate(s)
        } catch (e: CalcException) {
            return e.message ?: ""
        }
        throw AssertionError("No error for $s")
    }

    @Test fun precedenceMultiplyBeforeAdd() = assertEquals(14.0, eval("2+3*4"), 1e-9)
    @Test fun brackets() = assertEquals(20.0, eval("(2+3)*4"), 1e-9)
    @Test fun powerIsRightAssociative() = assertEquals(512.0, eval("2^3^2"), 1e-9)
    @Test fun unaryMinusBindsLooserThanPower() = assertEquals(-4.0, eval("-2^2"), 1e-9)
    @Test fun division() = assertEquals(2.5, eval("10/4"), 1e-9)
    @Test fun subtractionIsLeftAssociative() = assertEquals(3.0, eval("10-4-3"), 1e-9)
    @Test fun percentAddsToBase() = assertEquals(220.0, eval("200 + 10%"), 1e-9)
    @Test fun percentSubtractsFromBase() = assertEquals(40.0, eval("50 - 20%"), 1e-9)
    @Test fun sinUsesDegrees() = assertEquals(0.5, eval("sin(30)"), 1e-9)
    @Test fun cosOfZero() = assertEquals(1.0, eval("cos(0)"), 1e-9)
    @Test fun asinOfOneIsNinetyDegrees() = assertEquals(90.0, eval("asin(1)"), 1e-9)
    @Test fun sqrtAndAbs() = assertEquals(6.0, eval("sqrt(16)+abs(-2)"), 1e-9)
    @Test fun factorial() = assertEquals(120.0, eval("5!"), 1e-9)
    @Test fun implicitMultiplicationBeforeBracket() = assertEquals(8.0, eval("2(3+1)"), 1e-9)
    @Test fun implicitMultiplicationBeforePi() = assertEquals(2 * Math.PI, eval("2pi"), 1e-9)
    @Test fun naturalLog() = assertEquals(1.0, eval("ln(e)"), 1e-9)
    @Test fun log10() = assertEquals(3.0, eval("log(1000)"), 1e-9)
    @Test fun displaySymbolsAreAccepted() = assertEquals(42.0, eval("6×7"), 1e-9)
    @Test fun divisionSymbol() = assertEquals(4.0, eval("8÷2"), 1e-9)
    @Test fun minusSignSymbol() = assertEquals(3.0, eval("5−2"), 1e-9)
    @Test fun radianModeSin() = assertEquals(1.0, Calculator.evaluate("sin(pi/2)", CalcOptions(degrees = false)), 1e-9)
    @Test fun expOfZero() = assertEquals(1.0, eval("exp(0)"), 1e-9)

    @Test fun emptyInputIsNothingToCalculate() = assertEquals("Nothing to calculate", errorOf("   "))
    @Test fun missingClosingBracket() = assertEquals("Unbalanced brackets", errorOf("(2+3"))
    @Test fun divideByZero() = assertEquals("Cannot divide by zero", errorOf("1/0"))
    @Test fun unknownCharacter() = assertEquals("Unknown character '#'", errorOf("2 # 3"))
    @Test fun unknownWord() = assertEquals("Unknown word 'foo'", errorOf("foo(2)"))
    @Test fun functionNeedsBrackets() = assertEquals("Put brackets after sin, like sin(30)", errorOf("sin 30"))
    @Test fun trailingOperator() = assertEquals("Something is missing at the end", errorOf("2+"))
    @Test fun twoNumbersInARow() = assertEquals("Unexpected '3'", errorOf("2 3"))
    @Test fun negativeFactorial() = assertEquals("Factorial needs a whole number of zero or more", errorOf("(-1)!"))
    @Test fun factorialTooLarge() = assertEquals("That number is too large for factorial", errorOf("171!"))
    @Test fun asinOutOfRange() = assertEquals("asin needs a number from -1 to 1", errorOf("asin(2)"))
    @Test fun lnOfZero() = assertEquals("ln needs a number above zero", errorOf("ln(0)"))
    @Test fun sqrtOfNegative() = assertEquals("Cannot take the square root of a negative number", errorOf("sqrt(-4)"))
    @Test fun negativeBaseFractionalPower() = assertEquals("That power is not a real number", errorOf("(-8)^(1/3)"))
    @Test fun overflowIsTooLarge() = assertEquals("The result is too large or undefined", errorOf("10^400"))

    @Test fun formatZero() = assertEquals("0", Calculator.format(0.0))
    @Test fun formatSimpleDecimal() = assertEquals("2.5", Calculator.format(2.5))
    @Test fun formatTenSignificantDigits() = assertEquals("0.3333333333", Calculator.format(1.0 / 3))
    @Test fun formatDropsTrailingZeros() = assertEquals("100", Calculator.format(100.0))
    @Test fun formatNegative() = assertEquals("-2.5", Calculator.format(-2.5))
    @Test fun formatFloatNoise() = assertEquals("0.3", Calculator.evaluateForDisplay("0.1+0.2"))
    @Test fun formatLargeUsesScientific() = assertEquals("1E+12", Calculator.format(1e12))
    @Test fun formatTinyUsesScientific() = assertEquals("1E-7", Calculator.format(1e-7))

    @Test fun historyIsNewestFirstAndCapped() {
        val h = CalcHistory(limit = 2)
        h.add(HistoryEntry("1+1", "2"))
        h.add(HistoryEntry("2+2", "4"))
        h.add(HistoryEntry("3+3", "6"))
        assertEquals(listOf("3+3", "2+2"), h.entries().map { it.expression })
    }

    @Test fun historyClears() {
        val h = CalcHistory()
        h.add(HistoryEntry("1", "1"))
        h.clear()
        assertEquals(0, h.entries().size)
    }
}
