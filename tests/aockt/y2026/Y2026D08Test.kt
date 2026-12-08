package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 8, "Word Pass")
class Y2026D08Test : AdventSpec<Y2026D08>({

    val exampleInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent()

    partOne { exampleInput shouldOutput "dceacbed" }
    partTwo { exampleInput shouldOutput "edebcaac" }

})
