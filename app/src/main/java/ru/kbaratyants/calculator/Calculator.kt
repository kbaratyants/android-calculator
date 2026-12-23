package ru.kbaratyants.calculator

private const val MAX_DIGITS = 15

/** Integers up to this magnitude are exact in a double and are shown without a fraction. */
private const val MAX_PLAIN_INTEGER = 1e15

enum class Operation(val symbol: String) {
    Add("+"),
    Subtract("-"),
    Multiply("*"),
    Divide("/");

    fun apply(left: Double, right: Double): Double = when (this) {
        Add -> left + right
        Subtract -> left - right
        Multiply -> left * right
        Divide -> left / right
    }
}

/**
 * Immediate-execution calculator: operations are applied left to right, without precedence.
 *
 * @property startsNewNumber the next digit replaces [display] instead of being appended to it
 */
data class Calculator(
    val display: String = "0",
    val accumulator: Double? = null,
    val pending: Operation? = null,
    val startsNewNumber: Boolean = true,
) {
    fun digit(digit: Char): Calculator = when {
        startsNewNumber || display == "0" -> copy(display = digit.toString(), startsNewNumber = false)
        display.count(Char::isDigit) >= MAX_DIGITS -> this
        else -> copy(display = display + digit)
    }

    fun point(): Calculator = when {
        startsNewNumber -> copy(display = "0.", startsNewNumber = false)
        '.' in display -> this
        else -> copy(display = "$display.")
    }

    fun operation(operation: Operation): Calculator {
        val value = if (startsNewNumber && pending != null) display.toDouble() else evaluate()
        return Calculator(display = format(value), accumulator = value, pending = operation)
    }

    fun result(): Calculator = Calculator(display = format(evaluate()))

    private fun evaluate(): Double {
        val current = display.toDouble()
        return if (pending != null && accumulator != null) pending.apply(accumulator, current) else current
    }
}

private fun format(value: Double): String =
    if (value % 1.0 == 0.0 && value > -MAX_PLAIN_INTEGER && value < MAX_PLAIN_INTEGER) {
        value.toLong().toString()
    } else {
        value.toString()
    }
