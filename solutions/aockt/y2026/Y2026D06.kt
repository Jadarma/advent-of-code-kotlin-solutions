package aockt.y2026

import aockt.util.parse
import aockt.util.spacial.Point
import io.github.jadarma.aockt.Solution

object Y2026D06 : Solution {

    /**
     * Represents the [wiring] of the lights, along with the instruction manual, denoting the desired positions of
     * [id1], [id2], and [id3], as well as the [target] ID for the light the elves are searching for.
     */
    private data class ChristmasLights(
        val wiring: Map<Int, Set<Int>>,
        val id1: Point,
        val id2: Point,
        val id3: Point,
        val target: Int,
    ) {

        /** Returns the IDs of the four corners. */
        val corners: List<Int>

        /** The width and height of the square light grid. */
        val gridSize: Int

        init {
            val a = wiring.filter { it.value.size == 2 }.keys.first()
            val distanceToOtherCorners = distancesFrom(a)
                .filterKeys { it != a && wiring.getValue(it).size == 2 }
                .entries.sortedBy { it.value }
            check(distanceToOtherCorners.size == 3) { "Did not find four corners." }
            val (b, distB) = distanceToOtherCorners[0]
            val (d, distD) = distanceToOtherCorners[1]
            val (c, distC) = distanceToOtherCorners[2]
            check(distB == distD && distC == distB * 2) { "The grid is not square." }
            gridSize = distB
            corners = listOf(a, b, c, d)
        }

        /** Calculate the distance from the [source] light to all other lights in the wiring. */
        fun distancesFrom(source: Int): Map<Int, Int> = buildMap {
            val seen = mutableSetOf<Int>()
            val queue = ArrayDeque<Pair<Int, Int>>()
            queue.add(source to 0)

            while (queue.isNotEmpty()) {
                val (node, depth) = queue.removeFirst()
                if (!seen.add(node)) continue
                put(node, depth)
                wiring.getValue(node).forEach { queue.addLast(it to depth + 1) }
            }
        }

        /**
         * Returns the 8 total orientations of the wiring (4 rotations and 4 reflections), as represented by the
         * corners, from top-left and clockwise.
         */
        fun orientations(): Set<List<Int>> = buildSet {
            val (a, b, c, d) = corners
            add(listOf(a, b, c, d))
            add(listOf(d, a, b, c))
            add(listOf(c, d, a, b))
            add(listOf(b, c, d, a))
            add(listOf(b, a, d, c))
            add(listOf(c, b, a, d))
            add(listOf(d, c, b, a))
            add(listOf(a, d, c, b))
        }

        /**
         * Returns the ID of the light in the center of the fixture.
         * The center is defined as the light that is the same distance away from all corners.
         */
        val centerId: Int
            get() = wiring.entries
                .filter { it.value.size == 2 }
                .map { distancesFrom(it.key) }
                .let { distances ->
                    wiring.keys.first { node ->
                        distances.map { it.getValue(node) }.toSet().size == 1
                    }
                }

        /**
         * Calculates the coordinates of the [target] ID, based on the wiring diagram and the hardcoded positions of
         * known [id1], [id2], and [id3] coordinates.
         */
        val targetCoordinates: Point?
            get() {
                for ((a, b, _, d) in orientations()) {
                    val dist1 = distancesFrom(1)
                    val dist2 = distancesFrom(2)
                    val dist3 = distancesFrom(3)
                    val distT = distancesFrom(target)

                    val origin = Point(
                        x = id1.x - (dist1.getValue(a) + dist1.getValue(d) - gridSize) / 2,
                        y = id1.y + (dist1.getValue(a) + dist1.getValue(b) - gridSize) / 2,
                    )
                    val origin2 = Point(
                        x = id2.x - (dist2.getValue(a) + dist2.getValue(d) - gridSize) / 2,
                        y = id2.y + (dist2.getValue(a) + dist2.getValue(b) - gridSize) / 2,
                    )
                    val origin3 = Point(
                        x = id3.x - (dist3.getValue(a) + dist3.getValue(d) - gridSize) / 2,
                        y = id3.y + (dist3.getValue(a) + dist3.getValue(b) - gridSize) / 2,
                    )

                    if (origin != origin2 || origin != origin3) continue

                    return Point(
                        x = origin.x + (distT.getValue(a) + distT.getValue(d) - gridSize) / 2,
                        y = origin.y - (distT.getValue(a) + distT.getValue(b) - gridSize) / 2,
                    )
                }

                return null
            }
    }

    /**
     * Parses the [input], and returns the [ChristmasLights] wiring, along with the pre-hardcoded instruction manual
     * values, using the version appropriate for the input size.
     */
    private fun parseInput(input: String): ChristmasLights = parse {
        val wiring = buildMap {
            for ((lhs, rhs) in input.lineSequence().map { it.split('-', limit = 2) }) {
                val left = lhs.toInt()
                val rhs = rhs.split(',').map(String::toInt)
                val leftSet = getOrPut(left) { mutableSetOf() }
                for (connection in rhs) {
                    leftSet.add(connection)
                    getOrPut(connection) { mutableSetOf() }.add(left)
                }
            }
        }

        return if (wiring.size < 10) {
            ChristmasLights(wiring, id1 = Point(11, 20), id2 = Point(10, 22), id3 = Point(12, 20), target = 7)
        } else {
            ChristmasLights(wiring, id1 = Point(47, 30), id2 = Point(29, 59), id3 = Point(56, 35), target = 2026)
        }
    }

    override fun partOne(input: String): Int =
        parseInput(input).centerId

    override fun partTwo(input: String): String =
        parseInput(input).targetCoordinates
            ?.let { "${it.x},${it.y}" }
            ?: "Not found."
}
