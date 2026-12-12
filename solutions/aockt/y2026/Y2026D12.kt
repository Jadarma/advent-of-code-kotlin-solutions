package aockt.y2026

import aockt.util.parse
import aockt.util.spacial.Direction
import aockt.util.spacial.Direction.*
import aockt.util.spacial.Grid
import aockt.util.spacial.Point
import aockt.util.spacial.contains
import aockt.util.spacial.get
import aockt.util.spacial.move
import aockt.util.spacial.opposite
import aockt.util.validation.assume
import io.github.jadarma.aockt.Solution

object Y2026D12 : Solution {

    /** Represents a recursive room in the unfathomable workshop. */
    private data class Room(
        val name: Char,
        val layout: Grid<Char>,
        val cost: Map<Set<Direction>, Long>,
    ) {
        constructor(name: Char, layout: Grid<Char>, mundane: Grid<Char>) : this(name, layout, mundaneOf(mundane))
    }

    /** Retrieves the coordinates of the entrance / exit points, assuming middle of edges. */
    private val Grid<*>.entrances: Map<Direction, Point>
        get() {
            assume(width == height) { "Expected square grid." }
            assume(width % 2 == 1) { "Expected odd-sized grid." }
            return mapOf(
                Up to Point(x = width / 2L, y = height - 1L),
                Right to Point(x = width - 1L, y = height / 2L),
                Down to Point(x = width / 2L, y = 0L),
                Left to Point(x = 0L, y = height / 2L),
            )
        }

    /** Pathfinds the mundane [layout] of a room, and returns the cost of traversing it in all possible paths. */
    private fun mundaneOf(layout: Grid<Char>): Map<Set<Direction>, Long> {
        fun distances(from: Point): Map<Point, Long> = buildMap {
            val seen = mutableSetOf<Point>()
            val queue = ArrayDeque<Pair<Point, Long>>()
            queue.add(from to 0L)
            while (queue.isNotEmpty()) {
                val (node, depth) = queue.removeFirst()
                if (!seen.add(node)) continue
                this[node] = depth
                Direction.all
                    .asSequence()
                    .map(node::move)
                    .filter { it in layout && layout[it] == '.' }
                    .map { it to depth + 1 }
                    .forEach(queue::addLast)
            }
        }

        return buildMap {
            val entrances = layout.entrances
            for (enter in entrances.keys) {
                val startPoint = entrances.getValue(enter)
                assume(layout[startPoint] == '.') { "Entrances do not match layout." }
                val cost = distances(startPoint)

                for (exit in entrances.keys) {
                    if (enter == exit) continue

                    val endPoint = entrances.getValue(exit)
                    assume(layout[endPoint] == '.') { "Entrances do not match layout." }
                    val distance = cost[endPoint] ?: continue

                    this[setOf(enter, exit)] = distance + 1
                }
            }
        }
    }

    /**
     * Given the [cost] of navigating through every sub-cell, analyze this room's [layout] and return the cost of travel
     * between exits.
     */
    private fun solve(layout: Grid<Char>, cost: Map<Char, Map<Set<Direction>, Long>>): Map<Set<Direction>, Long> {

        val entrances = layout.entrances
        val exits = entrances.values.toSet()

        /** Calculate the cost of exiting through any other possible directions after [enter]ing the room. */
        fun distances(enter: Direction): Map<Direction, Long> = buildMap {
            val seen = mutableSetOf<Point>()
            val queue = ArrayDeque<Triple<Direction, Point, Long>>()
            queue.add(Triple(enter, entrances.getValue(enter), 0L))

            while (queue.isNotEmpty()) {
                val (enterFrom, node, costSoFar) = queue.removeFirst()
                if (!seen.add(node)) continue

                val currentRoom = layout[node]
                val currentCost = cost.getValue(currentRoom).filterKeys { enterFrom in it }

                if (costSoFar != 0L && node in exits) {
                    val exitTo = entrances.entries.first { it.value == node }.key
                    val exitCost = currentCost[setOf(enterFrom, exitTo)]
                    if (exitCost != null) {
                        val currentExit = costSoFar + exitCost
                        val currentBest = this[exitTo] ?: Long.MAX_VALUE
                        this[exitTo] = minOf(currentExit, currentBest)
                    }
                }

                Direction.all
                    .asSequence()
                    .filter { node.move(it) in layout }
                    .mapNotNull { exitTo ->
                        setOf(enterFrom, exitTo).takeIf { it in currentCost }?.let { path ->
                            Triple(
                                exitTo.opposite,
                                node.move(exitTo),
                                costSoFar + currentCost.getValue(path),
                            )
                        }
                    }
                    .forEach(queue::addLast)
            }
        }

        return buildMap {
            for (start in entrances.keys) {
                val cost = distances(start)
                for (end in entrances.keys) {
                    if (start == end) continue
                    val distance = cost[end] ?: continue
                    this[setOf(start, end)] = distance
                }
            }
        }
    }

    /** Parse the [input] and return the workshop [Room] schematics. */
    private fun parseInput(input: String): List<Room> = parse {
        val labelRegex = Regex("""^Room "([a-zA-Z0-9])":$""")
        input
            .splitToSequence("\n\n\n")
            .map { it.split("\n\n") }
            .map { (label, recursive, mundane) ->
                Room(
                    name = labelRegex.matchEntire(label)!!.groupValues[1].single(),
                    layout = Grid(recursive),
                    mundane = Grid(mundane),
                )
            }
            .toList()
    }

    override fun partOne(input: String): Any {
        val schematics = parseInput(input)
        val rooms = schematics.map { it.name }.toSet()
        val layout = schematics.associate { it.name to it.layout }
        var costs = schematics.associate { it.name to it.cost }

        repeat(8) {
            costs = rooms.associateWith { solve(layout.getValue(it), costs) }
        }

        return solve(layout.getValue('T'), costs)
            .getValue(setOf(Left, Right))
            .dec()
    }
}
