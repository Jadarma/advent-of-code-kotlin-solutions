package aockt.y2026

import aockt.util.Pathfinding.search
import aockt.util.parse
import aockt.util.spacial.Direction
import aockt.util.spacial.Grid
import aockt.util.spacial.Point
import aockt.util.spacial.get
import aockt.util.spacial.contains
import aockt.util.spacial.move
import aockt.util.spacial.points
import aockt.y2026.Y2026D10.Cell.*
import io.github.jadarma.aockt.Solution
import kotlin.collections.filter
import kotlin.collections.set
import kotlin.to

object Y2026D10 : Solution {

    /** The possible contents of a time crystal maze. */
    private enum class Cell { Crystal, Path, Robot, Shelter }

    /**
     * Calculates and assigns each _(non-crystal)_ cell in the grid to the minimum steps required to reach a shelter
     * from it.
     */
    private fun distances(maze: Grid<Cell>): Map<Point, Int> = buildMap {
        for (shelter in maze.points().filter { it.value == Shelter }.map { it.position }) {
            val seen = mutableSetOf<Point>()
            val queue = ArrayDeque<Pair<Point, Int>>()
            queue.add(shelter to 0)
            while (queue.isNotEmpty()) {
                val (node, depth) = queue.removeFirst()
                if (!seen.add(node)) continue
                this[node] = depth
                Direction.all
                    .map(node::move)
                    .filter { it in maze && maze[it] != Crystal }
                    .map { it to depth + 1 }
                    .forEach(queue::addLast)
            }
        }
    }

    /** Parse the [input] and return the list of maze layouts. */
    private fun parseInput(input: String): List<Grid<Cell>> = parse {
        input
            .split("\n\n")
            .map { maze ->
                Grid(maze) {
                    when (it) {
                        '#' -> Crystal
                        '.' -> Path
                        '@' -> Robot
                        'S' -> Shelter
                        else -> error("Invalid input.")
                    }
                }
            }
    }

    override fun partOne(input: String): Long = parseInput(input).map { maze ->
        val distances = distances(maze)
        maze
            .points()
            .filter { it.value == Robot }
            .map { it.position }
            .sumOf { robot -> distances.getValue(robot).toLong() }
    }.reduce(Long::times)

    override fun partTwo(input: String): Long = parseInput(input).map { maze ->
        val distances = distances(maze)
        search(
            start = maze.points().filter { it.value == Robot }.map { it.position }.toList(),
            goalFunction = { state -> state.all { maze[it] == Shelter } },
            neighbours = { state: List<Point> ->
                Direction.all.map { direction ->
                    state.map { robot: Point ->
                        robot
                            .move(direction)
                            .takeIf { it in maze && maze[it] != Crystal }
                            ?: robot
                    } to 1
                }
            },
            heuristic = { state -> state.maxOf { distances.getValue(it) } },
        )?.cost?.toLong() ?: error("Cant find it.")
    }.reduce(Long::times)
}
