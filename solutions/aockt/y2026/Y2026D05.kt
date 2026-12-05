package aockt.y2026

import aockt.util.parse
import aockt.y2026.Y2026D05.Button.*
import io.github.jadarma.aockt.Solution

object Y2026D05 : Solution {

    /** Represents the function of a fancy microwave button. */
    private sealed class Button(private val transform: (Int) -> Int) {

        /** Applies the button action to the microwave [display]; does not account for digit limit. */
        fun press(display: Int): Int = transform(display)

        object Backspace : Button({ it / 10 })
        object Octal : Button({ it.toString(radix = 8).toInt() })
        class Append(value: Int) : Button({ if (it == 0) value else "$it$value".toInt() })
        class Divide(value: Int) : Button({ it / value })
        class Multiply(value: Int) : Button({ it * value })
        class Replace(old: Int, value: Int) : Button({
            it.toString().replace(old.toString(), value.toString()).toInt()
        })
    }

    /** Parse the [input] and return the set of buttons on the elf's fancy microwave. */
    private fun parseInput(input: String): Set<Button> = parse {
        input
            .splitToSequence(" ")
            .map { it.removeSurrounding("[", "]") }
            .map {
                when {
                    it == "bksp" -> Backspace
                    it == "oct" -> Octal
                    it.startsWith("/") -> Divide(it.removePrefix("/").toInt())
                    it.startsWith("*") -> Multiply(it.removePrefix("*").toInt())
                    it.contains("->") -> it.split("->", limit = 2).let { (a, b) -> Replace(a.toInt(), b.toInt()) }
                    else -> Append(it.toInt())
                }
            }
            .toSet()
    }

    override fun partOne(input: String): Int {
        val buttons = parseInput(input)
        val results = mutableSetOf<Int>()

        for (x in buttons) {
            for (y in buttons) {
                for (z in buttons) {
                    results += x.press(y.press(z.press(0)))
                }
            }
        }

        return results.sum()
    }

    override fun partTwo(input: String): Int {
        val buttons = parseInput(input)
        val results = mutableSetOf<Int>()

        fun recurse(display: Int): Unit =
            if (display > 9999 || !results.add(display)) return
            else buttons.forEach { recurse(it.press(display)) }
        recurse(0)

        return results.sum()
    }
}
