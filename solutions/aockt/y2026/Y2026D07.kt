package aockt.y2026

import aockt.util.parse
import aockt.util.spacial.Point
import aockt.util.validation.assume
import aockt.y2026.Y2026D07.Instruction.*
import com.microsoft.z3.* // 🔔 Shame!
import io.github.jadarma.aockt.Solution

object Y2026D07 : Solution {

    /** Location instructions for the emergency backup shovel. */
    private sealed interface Instruction {
        val name: String

        data class KnownPosition(override val name: String, val position: Point) : Instruction
        data class AtOffset(override val name: String, val from: String, val offset: Point) : Instruction
        data class Between(override val name: String, val first: String, val second: String) : Instruction
    }

    /** Parse the input and return the list of [Instruction]s. */
    private fun parseInput(input: String): List<Instruction> = parse {
        val knownRegex = Regex("""^(\w+) is at (\d+),(\d+)$""")
        val atOffsetRegex = Regex("""^(\w+) is ([+-]\d+),([+-]\d+) from (\w+)$""")
        val betweenRegex = Regex("""^(\w+) is between (\w+) and (\w+)$""")

        input
            .lineSequence()
            .map { line ->
                when {
                    "at" in line -> {
                        val (name, x, y) = knownRegex.matchEntire(line)!!.destructured
                        KnownPosition(name, Point(x.toLong(), y.toLong()))
                    }

                    "from" in line -> {
                        val (name, x, y, ref) = atOffsetRegex.matchEntire(line)!!.destructured
                        AtOffset(name, ref, Point(x.toLong(), y.toLong()))
                    }

                    "between" in line -> {
                        val (name, first, second) = betweenRegex.matchEntire(line)!!.destructured
                        Between(name, first, second)
                    }

                    else -> error("Invalid instruction: $line")
                }
            }
            .toList()
    }

    override fun partOne(input: String): String {
        val instructions = parseInput(input)
        val memo = instructions.associateBy { it.name }.toMutableMap()

        fun update(name: String, location: Point): Point {
            memo[name] = KnownPosition(name, location)
            return location
        }

        fun eval(name: String): Point = when (val expr = memo.getValue(name)) {
            is KnownPosition -> {
                expr.position
            }

            is Between -> {
                val (ax, ay) = eval(expr.first)
                val (bx, by) = eval(expr.second)
                update(name, Point((ax + bx) / 2, (ay + by) / 2))
            }

            is AtOffset -> {
                val (dx, dy) = expr.offset
                val (x, y) = eval(expr.from)
                update(name, Point(x + dx, y + dy))
            }
        }

        return eval("SHOVEL").let { "${it.x},${it.y}" }
    }

    override fun partTwo(input: String): String {
        val instructions = parseInput(input)
        return Context().use { ctx ->
            val solver = ctx.mkSolver()
            val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
            val two = ctx.mkReal(2)

            fun point(name: String) = vars.getOrPut(name) {
                ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
            }

            for (instruction in instructions) {
                when (instruction) {
                    is KnownPosition -> {
                        val (x, y) = point(instruction.name)
                        solver.add(ctx.mkEq(x, ctx.mkReal(instruction.position.x)))
                        solver.add(ctx.mkEq(y, ctx.mkReal(instruction.position.y)))
                    }

                    is AtOffset -> {
                        val (ax, ay) = point(instruction.name)
                        val (bx, by) = point(instruction.from)
                        solver.add(ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(instruction.offset.x))))
                        solver.add(ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(instruction.offset.y))))
                    }

                    is Between -> {
                        val (cx, cy) = point(instruction.name)
                        val (ax, ay) = point(instruction.first)
                        val (bx, by) = point(instruction.second)
                        solver.add(ctx.mkEq(ctx.mkMul(cx, two), ctx.mkAdd(ax, bx)))
                        solver.add(ctx.mkEq(ctx.mkMul(cy, two), ctx.mkAdd(ay, by)))
                    }
                }
            }

            // Prepare for the worst.
            val z3Error = "Not even Z3 can save you now!"
            assume(solver.check() == Status.SATISFIABLE) { z3Error }
            fun Expr<*>.toLong(): Long {
                assume(this is RatNum) { z3Error }
                return numerator.int64 / denominator.int64
            }

            // Hope for the best.
            val model = solver.model
            val (px, py) = point("X")
            Point(
                x = model.eval(px, true).toLong(),
                y = model.eval(py, true).toLong(),
            )
        }.let { "${it.x},${it.y}" }
    }
}
