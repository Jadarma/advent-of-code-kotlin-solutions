package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 3, "Foggy Forest")
object Y2026D03Test : AdventSpec<Y2026D03>({

    partOne {
        listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """.trimIndent(),
            """
                .#..#
                .....
                .....
                .#..#
                .....
            """.trimIndent(),
            """
                .....
                .....
                .##..
                .##..
                .....
            """.trimIndent(),
            """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
            """.trimIndent(),
        ) shouldAllOutput 1

        listOf(
            """
                #..#
                .##.
                .##.
                #..#
            """.trimIndent(),
            """
                #...#
                .....
                ..#.#
                .....
                #.#.#
            """.trimIndent(),
            """
                #...#..
                .......
                ..#...#
                .......
                #...#..
                .......
                ..#...#
            """.trimIndent(),
            """
                .##..
                .##.#
                .....
                #.##.
                ..##.
            """.trimIndent(),
        ) shouldAllOutput 2

        """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent() shouldOutput 5

        """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent() shouldOutput 30
    }

    partTwo {
        listOf(
            """
                #...#
                .....
                .....
                .....
                #...#
            """.trimIndent(),
            """
                .#...
                ....#
                .....
                #....
                ...#.
            """.trimIndent(),
            """
                ..#..
                .....
                #...#
                .....
                ..#..
            """.trimIndent(),
            """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
            """.trimIndent(),
        ) shouldAllOutput 1

        listOf(
            """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
            """.trimIndent(),
            """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
            """.trimIndent()
        ) shouldAllOutput 6

        """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent() shouldOutput 5

        """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent() shouldOutput 196
    }
})
