package com.arpit.floatlauncher.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class CalcException(message: String) : Exception(message)

data class CalcOptions(val degrees: Boolean = true)

data class HistoryEntry(val expression: String, val result: String)

/** Newest first, capped. */
class CalcHistory(private val limit: Int = 20) {
    private val items = mutableListOf<HistoryEntry>()

    fun add(entry: HistoryEntry) {
        items.add(0, entry)
        while (items.size > limit) items.removeAt(items.size - 1)
    }

    fun entries(): List<HistoryEntry> = items.toList()

    fun clear() = items.clear()
}

object Calculator {
    private val FUNCTIONS = setOf("sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "sqrt", "abs", "exp")

    /** Maps display symbols to the plain operators the parser reads. */
    fun normalise(input: String): String = input
        .replace('×', '*')
        .replace('÷', '/')
        .replace('−', '-')
        .replace("π", "pi")
        .trim()

    fun evaluate(input: String, options: CalcOptions = CalcOptions()): Double {
        val src = normalise(input)
        if (src.isEmpty()) throw CalcException("Nothing to calculate")
        val value = Parser(tokenize(src), options).parseAll()
        if (value.isNaN() || value.isInfinite()) throw CalcException("The result is too large or undefined")
        return value
    }

    fun evaluateForDisplay(input: String, options: CalcOptions = CalcOptions()): String =
        format(evaluate(input, options))

    /** Up to 10 significant digits, no trailing zeros. */
    fun format(value: Double): String {
        if (value == 0.0) return "0"
        val bd = BigDecimal(value).round(MathContext(10, RoundingMode.HALF_EVEN)).stripTrailingZeros()
        val magnitude = abs(value)
        return if (magnitude >= 1e12 || magnitude < 1e-6) bd.toString() else bd.toPlainString()
    }

    private enum class Kind { NUMBER, WORD, OP, LP, RP }

    private class Token(val kind: Kind, val text: String, val number: Double = 0.0)

    private fun tokenize(src: String): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < src.length) {
            val c = src[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < src.length && (src[i].isDigit() || src[i] == '.')) i++
                    val text = src.substring(start, i)
                    val value = text.toDoubleOrNull() ?: throw CalcException("The number '$text' is not valid")
                    out.add(Token(Kind.NUMBER, text, value))
                }
                c.isLetter() -> {
                    val start = i
                    while (i < src.length && src[i].isLetter()) i++
                    out.add(Token(Kind.WORD, src.substring(start, i).lowercase()))
                }
                c in "+-*/^!%" -> {
                    out.add(Token(Kind.OP, c.toString()))
                    i++
                }
                c == '(' -> {
                    out.add(Token(Kind.LP, "("))
                    i++
                }
                c == ')' -> {
                    out.add(Token(Kind.RP, ")"))
                    i++
                }
                else -> throw CalcException("Unknown character '$c'")
            }
        }
        return out
    }

    /** A value, plus the raw number if the term was a single "n%" (used for x + n% = x + x*n/100). */
    private data class Term(val value: Double, val percentOf: Double? = null)

    private class Parser(private val tokens: List<Token>, private val options: CalcOptions) {
        private var pos = 0

        fun parseAll(): Double {
            if (tokens.isEmpty()) throw CalcException("Nothing to calculate")
            val v = expression()
            if (pos < tokens.size) {
                if (tokens[pos].kind == Kind.RP) throw CalcException("Unbalanced brackets")
                throw CalcException("Unexpected '${tokens[pos].text}'")
            }
            return v
        }

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun isOp(t: Token?, s: String): Boolean = t != null && t.kind == Kind.OP && t.text == s

        private fun expression(): Double {
            var left = term().value
            while (isOp(peek(), "+") || isOp(peek(), "-")) {
                val op = tokens[pos].text
                pos++
                val r = term()
                val rhs = if (r.percentOf != null) left * r.percentOf / 100.0 else r.value
                left = if (op == "+") left + rhs else left - rhs
            }
            return left
        }

        private fun term(): Term {
            val first = factor()
            var value = first.value
            var factors = 1
            var pct: Double? = first.percentOf
            while (true) {
                val t = peek() ?: break
                if (isOp(t, "*") || isOp(t, "/")) {
                    pos++
                    val r = factor().value
                    value = if (t.text == "*") {
                        value * r
                    } else {
                        if (r == 0.0) throw CalcException("Cannot divide by zero")
                        value / r
                    }
                    factors++
                    pct = null
                } else if (t.kind == Kind.LP || t.kind == Kind.WORD) {
                    value *= factor().value
                    factors++
                    pct = null
                } else {
                    break
                }
            }
            return Term(value, if (factors == 1) pct else null)
        }

        private fun factor(): Term {
            val t = peek()
            if (isOp(t, "-")) {
                pos++
                return Term(-factor().value)
            }
            if (isOp(t, "+")) {
                pos++
                return factor()
            }
            return power()
        }

        private fun power(): Term {
            val base = postfix()
            if (isOp(peek(), "^")) {
                pos++
                val exponent = factor()
                val result = base.value.pow(exponent.value)
                if (result.isNaN()) throw CalcException("That power is not a real number")
                return Term(result)
            }
            return base
        }

        private fun postfix(): Term {
            var t = primary()
            while (true) {
                val p = peek()
                if (isOp(p, "!")) {
                    pos++
                    t = Term(factorial(t.value))
                } else if (isOp(p, "%")) {
                    pos++
                    t = Term(t.value / 100.0, percentOf = t.value)
                } else {
                    break
                }
            }
            return t
        }

        private fun primary(): Term {
            val t = peek() ?: throw CalcException("Something is missing at the end")
            return when (t.kind) {
                Kind.NUMBER -> {
                    pos++
                    Term(t.number)
                }
                Kind.LP -> {
                    pos++
                    val v = expression()
                    if (peek()?.kind != Kind.RP) throw CalcException("Unbalanced brackets")
                    pos++
                    Term(v)
                }
                Kind.WORD -> {
                    pos++
                    when {
                        t.text == "pi" -> Term(PI)
                        t.text == "e" -> Term(E)
                        t.text !in FUNCTIONS -> throw CalcException("Unknown word '${t.text}'")
                        peek()?.kind != Kind.LP -> throw CalcException("Put brackets after ${t.text}, like ${t.text}(30)")
                        else -> {
                            pos++
                            val arg = expression()
                            if (peek()?.kind != Kind.RP) throw CalcException("Unbalanced brackets")
                            pos++
                            Term(applyFunction(t.text, arg))
                        }
                    }
                }
                else -> throw CalcException("Unexpected '${t.text}'")
            }
        }

        private fun toAngle(x: Double): Double = if (options.degrees) Math.toRadians(x) else x

        private fun fromAngle(r: Double): Double = if (options.degrees) Math.toDegrees(r) else r

        private fun applyFunction(name: String, x: Double): Double = when (name) {
            "sin" -> sin(toAngle(x))
            "cos" -> cos(toAngle(x))
            "tan" -> tan(toAngle(x))
            "asin" -> {
                if (abs(x) > 1) throw CalcException("asin needs a number from -1 to 1")
                fromAngle(asin(x))
            }
            "acos" -> {
                if (abs(x) > 1) throw CalcException("acos needs a number from -1 to 1")
                fromAngle(acos(x))
            }
            "atan" -> fromAngle(atan(x))
            "ln" -> {
                if (x <= 0) throw CalcException("ln needs a number above zero")
                ln(x)
            }
            "log" -> {
                if (x <= 0) throw CalcException("log needs a number above zero")
                log10(x)
            }
            "sqrt" -> {
                if (x < 0) throw CalcException("Cannot take the square root of a negative number")
                sqrt(x)
            }
            "abs" -> abs(x)
            else -> exp(x)
        }

        private fun factorial(x: Double): Double {
            if (x < 0 || x != floor(x)) throw CalcException("Factorial needs a whole number of zero or more")
            if (x > 170) throw CalcException("That number is too large for factorial")
            var result = 1.0
            var i = 2
            val n = x.toInt()
            while (i <= n) {
                result *= i
                i++
            }
            return result
        }
    }
}
