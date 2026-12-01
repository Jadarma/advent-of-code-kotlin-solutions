package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 1, "Dusty Shed")
class Y2026D01Test : AdventSpec<Y2026D01>({

    val exampleInput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent()

    partOne { exampleInput shouldOutput 186276 }
    partTwo { exampleInput shouldOutput 193050 }
})
