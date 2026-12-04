package aockt.y2026

import io.github.jadarma.aockt.Solution

object Y2026D04 : Solution {

    /** Analyze the [barcode] and calculate the minimum pattern length required to re-label it. */
    private fun solve(barcode: String): Int {
        var pattern = charArrayOf('?')
        loop@ while (pattern.size < barcode.length) {
            for (index in barcode.indices) {
                val color = barcode[index]
                val patternIndex = index % pattern.size
                val patternColor = pattern[patternIndex]
                when {
                    color == '?' || color == patternColor -> continue
                    patternColor == '?' -> pattern[patternIndex] = color
                    else -> {
                        pattern = CharArray(pattern.size + 1) { '?' }
                        pattern[index % pattern.size] = color
                        continue@loop
                    }
                }
            }
            return pattern.size
        }
        return barcode.length
    }

    override fun partOne(input: String): Int = input.lines().sumOf(::solve)
    override fun partTwo(input: String): Int = input.replace("\n", "").let(::solve)
}
