package aockt.y2026

import aockt.util.parse
import io.github.jadarma.aockt.Solution

object Y2026D02 : Solution {

    /** Represents a colored farmland waypoint. */
    private enum class Waypoint {

        Red, Orange, Yellow, Green, Blue, Violet;

        /** Calculates the travel distance to the [next] waypoint, assuming the enum order as the pattern. */
        infix fun distanceTo(next: Waypoint): Int =
            if (this.ordinal < next.ordinal) next.ordinal - this.ordinal
            else next.ordinal + Waypoint.entries.size - this.ordinal

        /** Start from here according to the [waypoints] instruction list and return the total distance traveled. */
        fun travel(waypoints: Iterable<Waypoint>): Long =
            waypoints
                .fold(0L to this) { (distance, current), next -> (distance + current.distanceTo(next)) to next }
                .first
    }

    /** Rearrange the [instructions] so that the total robot travel distance from the [startingPoint] is maximized. */
    private fun rearrange(instructions: List<Waypoint>, startingPoint: Waypoint = Waypoint.Red): List<Waypoint> {
        val instructionPool = instructions.groupingBy { it }.eachCount().toMutableMap()
        fun takeIfAvailable(waypoint: Waypoint): Boolean {
            val remaining = instructionPool[waypoint]?.takeIf { it > 0 } ?: return false
            instructionPool[waypoint] = remaining - 1
            return true
        }

        fun Waypoint.ideals(): Sequence<Waypoint> = sequence {
            val total = Waypoint.entries.size
            for (next in total downTo 1) {
                yield(Waypoint.entries[(ordinal + next) % total])
            }
        }

        return buildList(capacity = instructions.size) {
            var current = startingPoint
            repeat(instructions.size) {
                current = current.ideals().first(::takeIfAvailable).also(::add)
            }
        }
    }

    /** Parse the [input] and return the robot instructions. */
    private fun parseInput(input: String): List<Waypoint> = parse {
        input.map {
            when (it) {
                'r' -> Waypoint.Red
                'o' -> Waypoint.Orange
                'y' -> Waypoint.Yellow
                'g' -> Waypoint.Green
                'b' -> Waypoint.Blue
                'v' -> Waypoint.Violet
                else -> error("Invalid input: '$it'.")
            }
        }
    }

    override fun partOne(input: String): Long = Waypoint.Red.travel(parseInput(input))
    override fun partTwo(input: String): Long = Waypoint.Red.travel(rearrange(parseInput(input)))
}
