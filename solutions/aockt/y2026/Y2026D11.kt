package aockt.y2026

import aockt.util.parse
import io.github.jadarma.aockt.Solution

object Y2026D11 : Solution {

    /** An instruction of the warehouse logistic software. */
    private data class Instruction(
        val add: Boolean,
        val delta: Long,
        val condition: Boolean?,
        val conditionValue: Long,
    ) {

        /** Apply the instruction on the [acc] register and return the new value. */
        fun eval(acc: Long): Long {
            when (condition) {
                false -> if (acc >= conditionValue) return acc
                true -> if (acc <= conditionValue) return acc
                null -> Unit
            }
            return if (add) acc + delta else delta - acc
        }

        /** Returns all the ranges of values that, when evaluated on this instruction would yield the [range] values. */
        fun backPropagation(range: LongRange): List<LongRange> {
            val prev =
                if (add) (range.first - delta)..(range.last - delta)
                else (delta - range.last)..(delta - range.first)

            val noopRange = when (condition) {
                true -> Long.MIN_VALUE..conditionValue
                false -> conditionValue..Long.MAX_VALUE
                null -> Long.MAX_VALUE..Long.MIN_VALUE
            }

            val applyRange = when (condition) {
                true -> conditionValue.inc()..Long.MAX_VALUE
                false -> Long.MIN_VALUE..conditionValue.dec()
                null -> Long.MIN_VALUE..Long.MAX_VALUE
            }

            return listOf(prev intersectWith applyRange, range intersectWith noopRange)
        }
    }

    /** Checks whether this and the [other] range intersect at any point. */
    private infix fun LongRange.intersectWith(other: LongRange): LongRange =
        maxOf(this.first, other.first)..minOf(this.last, other.last)

    /** Returns a new sorted list of ranges that contains all values from the previous, without any overlaps. */
    fun Iterable<LongRange>.removeOverlaps(): List<LongRange> = buildList {
        val ranges = this@removeOverlaps
            .filterNot(LongRange::isEmpty)
            .sortedBy(LongRange::first)
        add(ranges.firstOrNull() ?: return@buildList)

        for (range in ranges) {
            val last = last()
            if (last.last >= range.first - 1) {
                this[lastIndex] = last.first..maxOf(last.last, range.last)
            } else {
                addLast(range)
            }
        }
    }

    /** Parse the [input], and return the list of [Instruction]s for the warehouse logistics software. */
    private fun parseInput(input: String): List<Instruction> = parse {
        val instructionRegex =
            Regex("""^acc = (?:acc \+ (?<add>-?\d+)|(?<sub>-?\d+) - acc)(?: if acc (?<cmp>[<>]) (?<imd>-?\d+))?$""")
        input
            .lineSequence()
            .map { instructionRegex.matchEntire(it)!!.groups }
            .map { groups ->
                val add = groups["add"]?.value?.toLong()
                val sub = groups["sub"]?.value?.toLong()
                val cmp = groups["cmp"]?.value?.let { it == ">" }
                val imd = groups["imd"]?.value?.toLong()
                Instruction(
                    add = add != null,
                    delta = add ?: sub ?: error("Invalid instruction."),
                    condition = cmp,
                    conditionValue = imd ?: 0L,
                )
            }
            .toList()
    }

    override fun partOne(input: String): Long =
        parseInput(input)
            .fold(2026L) { acc, instruction -> instruction.eval(acc) }

    override fun partTwo(input: String): Long =
        parseInput(input)
            .asReversed()
            .fold(listOf(2026L..2026L)) { acc, instruction ->
                acc
                    .flatMap(instruction::backPropagation)
                    .removeOverlaps()
            }
            .sumOf { it.last - it.first + 1 }
}
