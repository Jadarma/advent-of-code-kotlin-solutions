package aockt.y2026

import io.github.jadarma.aockt.AdventDay
import io.github.jadarma.aockt.AdventSpec

@AdventDay(2026, 4, "Perilous Pier")
class Y2026D04Test : AdventSpec<Y2026D04>({

    partOne {
        "rgbrgbrgbr" shouldOutput 3
        "?rv" shouldOutput 2
        "o??v???y" shouldOutput 5
        "??bg?v??" shouldOutput 4
        "??b?????" shouldOutput 1
        "???" shouldOutput 1
        """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """.trimIndent() shouldOutput 16
    }

    partTwo {
        """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """.trimIndent() shouldOutput 16
    }
})
