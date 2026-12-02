package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 2, "Fulminating Farmland")
class Y2026D02Test : AdventSpec<Y2026D02>({

    partOne {
        "obbvb" shouldOutput 16
        "roygbv" shouldOutput 11
        "vbgyor" shouldOutput 30
        "vvvvvv" shouldOutput 35
    }

    partTwo {
        "rybryb" shouldOutput 32
        "vrvbvg" shouldOutput 33
        "groovyyoyo" shouldOutput 55
        "roygbvroygbvroygbv" shouldOutput 103
    }
})
