package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 6, "Obscured Airfield")
class Y2026D06Test : AdventSpec<Y2026D06>({

    val exampleInput = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent()

    partOne { exampleInput shouldOutput 6 }
    partTwo { exampleInput shouldOutput "12,22" }

})
