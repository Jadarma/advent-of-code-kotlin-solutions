package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 5, "Rhythmic Factory")
class Y2026D05Test : AdventSpec<Y2026D05>({

    val exampleInput = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    partOne { exampleInput shouldOutput 4268 }
    partTwo { exampleInput shouldOutput 35_332_647 }

})
