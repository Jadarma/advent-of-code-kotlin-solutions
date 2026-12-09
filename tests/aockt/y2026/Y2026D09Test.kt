package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 9, "Peaceful Parlor")
class Y2026D09Test : AdventSpec<Y2026D09>({

    val smallExample = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent()

    val largeExample = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent()

    partOne {
        """
            F-7
            |#|
            L-J
        """.trimIndent() shouldOutput 50_104
        smallExample shouldOutput 290_521
        largeExample shouldOutput 1_853_455
    }

    partTwo {
        smallExample shouldOutput 662_985
        largeExample shouldOutput 2_663_193
    }
})
