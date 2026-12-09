package aockt.y2026

import aockt.util.parse
import aockt.util.spacial.Direction
import aockt.util.spacial.Direction.*
import aockt.util.spacial.MutableGrid
import aockt.util.spacial.Point
import aockt.util.spacial.contains
import aockt.util.spacial.get
import aockt.util.spacial.getOrNull
import aockt.util.spacial.move
import aockt.util.spacial.opposite
import aockt.util.spacial.points
import aockt.util.spacial.set
import aockt.util.validation.assume
import aockt.y2026.Y2026D09.Trace.*
import io.github.jadarma.aockt.Solution
import kotlin.collections.set

object Y2026D09 : Solution {

    /** The possible circuit traces for an ice cream machine PCB. */
    private enum class Trace(val connections: Set<Direction>, val basePrintTime: Int) {
        Obstruction(emptySet(), 0),
        Damaged(Direction.all.toSet(), 0),
        Vertical(setOf(Down, Up), 2),
        Horizontal(setOf(Left, Right), 3),
        CornerDR(setOf(Down, Right), 5),
        CornerDL(setOf(Down, Left), 7),
        CornerUR(setOf(Up, Right), 11),
        CornerUL(setOf(Up, Left), 13),
    }

    /** An ice cream machine PCB. */
    private class PCB(private val traces: MutableGrid<Trace>) {

        /**
         * Tracks the unique groups each trace cell belongs to.
         * In a functional circuit, there should be only one contiguous loop.
         */
        private val groups = mutableMapOf<Point, Int>()

        /** Compute the initial groups. */
        init {
            var group = 0
            val seen = mutableSetOf<Point>()

            for ((position, _) in traces.points().filter { it.value.connections.size == 2 }) {
                if (position in seen) continue
                val queue = ArrayDeque<Point>().apply { add(position) }
                while (queue.isNotEmpty()) {
                    val cell = queue.removeFirst()
                    val trace = traces.getOrNull(cell)
                    assume(trace != null && trace.connections.size == 2) { "Somehow queued a bad trace!" }
                    seen.add(cell)
                    groups[cell] = group
                    traces[cell]
                        .connections
                        .map(cell::move)
                        .filter { it in traces && it !in seen }
                        .filter { traces[it].connections.size == 2 }
                        .forEach(queue::add)
                }
                group++
            }

            require(groups.isNotEmpty()) { "No traces given, this PCB is trash!" }
        }

        /** Prints the total time cost of 3D printing out the traces of the current configuration, in microseconds. */
        fun printCost(): Long = traces.points().sumOf { (loc, value) ->
            value.basePrintTime * (traces.height - loc.y + loc.x * 1000L)
        }

        /**
         * Updates the grid cell at the given [point] with the new trace [value].
         * Also handles updating the groups of existing traces.
         */
        private fun update(point: Point, value: Trace) {
            check(value.connections.size == 2) { "You shouldn't obstruct or damage the PCB further!" }
            traces[point] = value

            val first = point
                .move(value.connections.first())
                .takeIf { it in traces && traces[it].connections.size == 2 }
                ?.let(groups::get)
            val second = point
                .move(value.connections.last())
                .takeIf { it in traces && traces[it].connections.size == 2 }
                ?.let(groups::get)

            when {
                first == null && second != null -> groups[point] = second
                first != null && second == null -> groups[point] = first
                first != null && second != null -> {
                    val group = minOf(first, second)
                    for (cell in groups.filterValues { it == first || it == second }.keys) {
                        groups[cell] = group
                    }
                    groups[point] = group
                }

                else -> groups[point] = groups.maxOf { it.value } + 1
            }
        }

        /**
         * For a given [point], look around and return all directions that the trace at that point could connect to.
         * If [forced] is also enabled, only return directions that lead to an unobstructed or damaged trace.
         */
        private fun neighbourConnections(point: Point, forced: Boolean): Set<Direction> =
            Direction.all
                .filter { direction ->
                    traces.getOrNull(point.move(direction)).let { neighbor ->
                        neighbor != null &&
                                (!forced || neighbor.connections.size == 2) &&
                                direction.opposite in neighbor.connections
                    }
                }
                .toSet()
                .apply {
                    check(!forced || size <= 2) { "Impossible. Cannot connect to more than two neighbours." }
                    check(forced || size >= 2) { "Impossible. Cannot connect to at least two neighbours." }
                }

        /**
         * Analyze the PCB and make corrections.
         * If [singleLoop], try to reconstruct it such that the entire circuit is connected.
         */
        fun deduce(singleLoop: Boolean) {

            /**
             * Takes a [point], and returns the set of [Direction]s the trace at this location _MUST_ connect to.
             * If the trace is not uniquely defined by exactly two directions, returns `null` instead.
             */
            fun forcedDirections(point: Point): Set<Direction>? {
                // Check if no choice because environment (walls, edges, blocked traces).
                val available = neighbourConnections(point, false)
                if (available.size == 2) return available

                // Check if no choice because previous open connections.
                val forced = neighbourConnections(point, true)
                if (forced.size == 2) return forced

                // Only bother deducing further if needing a single loop and already have one fixed input.
                if (!singleLoop || forced.size != 1) return null

                val input = forced.single()
                val candidates = available - input

                // Filter out candidates that, if picked, would force the next cell to close the loop.
                val possible = candidates.filter { direction ->
                    val next = point.move(direction)
                    val forcedOfNext = neighbourConnections(next, true)
                    if (forcedOfNext.isEmpty()) return@filter true
                    if (forcedOfNext.size == 2) return@filter false

                    val previousGroup = groups[point.move(input)]
                    val nextGroup = groups[next.move(forcedOfNext.single())]
                    previousGroup != nextGroup
                }

                return if (possible.size == 1) setOf(possible.single(), input)
                else null
            }

            val deductions = Trace.entries.filter { it.connections.size == 2 }.associateBy { it.connections }
            var modified: Boolean

            do {
                modified = false

                traces.points()
                    .filter { it.value == Damaged }
                    .map { it.position }
                    .forEach { cell ->
                        forcedDirections(cell)?.let { forced ->
                            update(cell, deductions.getValue(forced))
                            modified = true
                        }
                    }
            } while (modified)

            if (singleLoop) {
                check(traces.points().none { it.value == Damaged }) { "Could not repair entire board!" }
                check(groups.maxOf { it.value } == 0) { "Could not reduce to single loop." }
            }
        }
    }

    /** Parse the [input] and return the [PCB] trace diagram. */
    private fun parseInput(input: String): PCB = parse {
        MutableGrid(input) {
            when (it) {
                '#' -> Obstruction
                '.' -> Damaged
                '|' -> Vertical
                '-' -> Horizontal
                'F' -> CornerDR
                '7' -> CornerDL
                'L' -> CornerUR
                'J' -> CornerUL
                else -> error("Invalid input.")
            }
        }.let(::PCB)
    }

    override fun partOne(input: String): Long = parseInput(input).apply { deduce(singleLoop = false) }.printCost()
    override fun partTwo(input: String): Long = parseInput(input).apply { deduce(singleLoop = true) }.printCost()
}
