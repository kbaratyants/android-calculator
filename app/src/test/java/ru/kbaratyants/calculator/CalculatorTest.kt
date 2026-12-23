package ru.kbaratyants.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorTest {
    private fun press(keys: String, from: Calculator = Calculator()): Calculator =
        keys.fold(from) { calculator, key ->
            when (key) {
                in '0'..'9' -> calculator.digit(key)
                '.' -> calculator.point()
                '=' -> calculator.result()
                else -> calculator.operation(Operation.entries.first { it.symbol == key.toString() })
            }
        }

    private fun assertDisplay(expected: String, keys: String) =
        assertEquals(keys, expected, press(keys).display)

    @Test
    fun `basic operations`() {
        assertDisplay("0", "")
        assertDisplay("5", "2+3=")
        assertDisplay("-1", "2-3=")
        assertDisplay("6", "2*3=")
        assertDisplay("2.5", "5/2=")
    }

    @Test
    fun `operations run left to right`() {
        assertDisplay("20", "2+3*4=")
        assertDisplay("5", "2+3*")
    }

    @Test
    fun `last pressed operation wins`() = assertDisplay("6", "2+-*3=")

    @Test
    fun `calculates in double`() {
        assertDisplay((0.1 + 0.2).toString(), "0.1+0.2=")
        assertDisplay((1.0 / 3).toString(), "1/3=")
        assertDisplay("1", "1/3*3=")
    }

    @Test
    fun `division by zero does not crash and can be continued`() {
        assertDisplay("Infinity", "1/0=")
        assertDisplay("NaN", "0/0=")
        assertDisplay("Infinity", "1/0=+1=")
        assertDisplay("7", "1/0=7")
        assertDisplay("0.", "1/0=.")
    }

    @Test
    fun `leading zeros and repeated points are ignored`() {
        assertDisplay("7", "007")
        assertDisplay("1.23", "1.2.3")
        assertDisplay("0.5", ".5")
        assertDisplay("5", "5.=")
    }

    @Test
    fun `digit after result starts a new number`() = assertDisplay("4", "2+3=4")

    @Test
    fun `result can be used in the next calculation`() = assertDisplay("10", "2+3=*2=")

    @Test
    fun `equals with a missing operand reuses the shown number`() = assertDisplay("10", "5+=")

    @Test
    fun `input length is limited`() = assertDisplay("9".repeat(15), "9".repeat(40))

    @Test
    fun `huge results keep working`() {
        val huge = press("9".repeat(15) + "*" + "9".repeat(15) + "=")
        assertEquals(999999999999999.0 * 999999999999999.0, huge.display.toDouble(), 0.0)
        assertEquals("0", press("*0=", huge).display)
    }
}
