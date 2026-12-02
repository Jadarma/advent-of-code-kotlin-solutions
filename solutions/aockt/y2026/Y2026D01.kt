package aockt.y2026

import aockt.util.parse
import io.github.jadarma.aockt.Solution

object Y2026D01 : Solution {

    /** Parse the input and return the list of box IDs. */
    private fun parseInput(input: String): List<Long> = parse {
        input
            .lineSequence()
            .map(String::toLong)
            .toList()
    }

    /** Count the boxes by their IDs, and return the product of the three most, (or [least]) common. */
    private fun List<Long>.solve(least: Boolean): Long =
        groupingBy { it }
            .eachCount()
            .entries.sortedBy { it.value }
            .run { if (least) take(3) else takeLast(3) }
            .map { it.key }
            .reduce(Long::times)

    override fun partOne(input: String): Long = parseInput(input).solve(false)
    override fun partTwo(input: String): Long = parseInput(input).solve(true)
}
