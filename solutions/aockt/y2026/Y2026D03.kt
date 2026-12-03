package aockt.y2026

import aockt.util.math.distinctPairs
import aockt.util.parse
import aockt.util.spacial.Grid
import aockt.util.spacial.Point
import aockt.util.spacial.getOrNull
import io.github.jadarma.aockt.Solution
import kotlin.sequences.filter

object Y2026D03 : Solution {

    /** Parse the [input] and return the forest map. */
    private fun parseInput(input: String): Grid<Boolean> = parse {
        Grid(input) { it == '#' }
    }

    /** Scan the [forest] and count how many tree locations form a grid-aligned square, [withRotation] or not. */
    private fun solve(forest: Grid<Boolean>, withRotation: Boolean): Int =
        sequence {
            for (y in forest.height - 1 downTo 0) {
                for (x in 0 until forest.width) {
                    if (forest[x, y]) yield(Point(x, y))
                }
            }
        }.asIterable()
            .distinctPairs()
            .filter { (a, b) -> a.x < b.x && withRotation || a.y == b.y }
            .count { (a, b) ->
                val dx = b.x - a.x
                val dy = a.y - b.y
                val c = Point(b.x - dy, b.y - dx)
                val d = Point(a.x - dy, a.y - dx)
                forest.getOrNull(c) == true && forest.getOrNull(d) == true
            }

    override fun partOne(input: String): Int = solve(parseInput(input), withRotation = false)
    override fun partTwo(input: String): Int = solve(parseInput(input), withRotation = true)
}
