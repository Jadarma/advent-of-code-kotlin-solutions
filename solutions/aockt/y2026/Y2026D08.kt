package aockt.y2026

import aockt.util.parse
import io.github.jadarma.aockt.Solution
import kotlin.math.sqrt

object Y2026D08 : Solution {

    /** Generate a Word-Pass from the following [seed], reading a password of given [length] from the [start] index. */
    private fun wordPass(seed: String, start: Long, length: Int): String {
        /**
         * Find the symbol at the given [index] in the extended seed by backtracking it to the original copy.
         * The key is that the seed suffix expands by triangular numbers at each step _(1, 3, 6, ...)_
         * - If index contained within seed, we know / found it; otherwise:
         * - Get the "extension index" by removing the seed length.
         * - Use the triangular root formula to find out which step generated that index.
         * - Calculate offset from "extension index" to the start of the "triangle block" added by that step.
         * - Adjust for the reversal of the previous step to get the previous index it was copied from.
         * - Repeat till found.
         */
        tailrec fun charAt(index: Long): Char {
            check(index >= 0) { "Oops! Underflow detected!" }
            if (index < seed.length) return seed[index.toInt()]
            val extIndex = index - seed.length
            val step = (sqrt(8 * extIndex + 1.0).toLong() - 1) / 2
            val fromEnd = step * (step + 1) / 2 - extIndex
            return charAt(2 * step + fromEnd)
        }

        return buildString(capacity = length) {
            repeat(length) { index ->
                append(charAt(start + index))
            }
        }
    }

    /** Parse the [input] and return the word-pass generation parameters: the seed, starting offset, and length. */
    private fun parseInput(input: String): Triple<String, Long, Int> = parse {
        val params = input.lines().map { it.substringAfter(": ") }
        Triple(params[0], params[1].toLong() - 1, params[2].toInt())
    }

    override fun partOne(input: String): String =
        parseInput(input).let { (seed, start, length) -> wordPass(seed, start, length) }

    override fun partTwo(input: String): String =
        parseInput(input).let { (seed, start, length) -> wordPass(seed, start + 100_000_000_000_000, length) }
}
