@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day07

import aoc.run
import utils.gcd
import utils.grid2d.Point

const val SAMPLE1 = """
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "10185,13797",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "?",
)

private fun part1(input: String): String {
    val inputs = input.trim().lines()
        .map { parse(it) }
        .associateBy { it.name }

    val memory = mutableMapOf<String, Point>()
    fun String.location(): Point = memory.getOrPut(this) {
        when (val formula = inputs[this]?.formula) {
            is Formula.Location -> formula.point
            is Formula.Relative -> formula.other.location() + formula.delta
            is Formula.Between -> (formula.start.location() + formula.end.location()) / 2
            else -> error("!")
        }
    }

    return "SHOVEL".location().let { (val x, val y) -> "$x,$y" }
}

private fun part2(input: String): String {
    val inputs = input.trim().lines()
        .map { parse(it) }
        .toSet()

    val locations = inputs.flatMapTo(mutableSetOf()) {
        buildList {
            add(it.name)
            when (it.formula) {
                is Formula.Location -> {}

                is Formula.Between -> {
                    add(it.formula.start)
                    add(it.formula.end)
                }

                is Formula.Relative -> {
                    add(it.formula.other)
                }
            }
        }
    }
        .toList()
        .sortedBy { if (it == "X") -1 else 0 } // Put 'X' at column=0

    if ("X" !in locations) return "?"

    val indexByLocation = locations.mapIndexed { index, location -> location to index }.toMap()

    val m = Array(inputs.size) { IntArray(locations.size) { 0 } }
    val bx = IntArray(inputs.size) { 0 }
    val by = IntArray(inputs.size) { 0 }

    for ([index, input] in inputs.withIndex()) {
        val row = m[index]
        when (val formula = input.formula) {
            is Formula.Location -> {
                row[indexByLocation[input.name]!!] = 1
                bx[index] = formula.point.x
                by[index] = formula.point.y
            }

            is Formula.Relative -> {
                row[indexByLocation[input.name]!!] = 1
                row[indexByLocation[formula.other]!!] = -1
                bx[index] = formula.delta.x
                by[index] = formula.delta.y
            }

            is Formula.Between -> {
                row[indexByLocation[input.name]!!] = 2
                row[indexByLocation[formula.start]!!] = -1
                row[indexByLocation[formula.end]!!] = -1
            }
        }
    }

    val mx = m.map { it.copyOf() }.toTypedArray()
    solve(mx, bx)
    val x = bx[0]

    val my = m.map { it.copyOf() }.toTypedArray()
    solve(my, by)
    val y = by[0]

    return "$x,$y"
}

private val LOCATION = """(?<name>[A-Z]+) is at (?<x>\d+),(?<y>\d+)""".toRegex()
private val RELATIVE = """(?<name>[A-Z]+) is (?<x>[+-]\d+),(?<y>[+-]\d+) from (?<other>[A-Z]+)""".toRegex()
private val BETWEEN = """(?<name>[A-Z]+) is between (?<start>[A-Z]+) and (?<end>[A-Z]+)""".toRegex()

fun parse(line: String): Input {
    LOCATION.matchEntire(line)?.destructured?.let { [name, x, y] ->
        return Input(name, Formula.Location(Point(x.toInt(), y.toInt())))
    }
    RELATIVE.matchEntire(line)?.destructured?.let { [name, x, y, other] ->
        return Input(name, Formula.Relative(Point(x.toInt(), y.toInt()), other))
    }
    BETWEEN.matchEntire(line)?.destructured?.let { [name, start, end] ->
        return Input(name, Formula.Between(start, end))
    }
    error("!")
}

data class Input(
    val name: String,
    val formula: Formula,
)

sealed interface Formula {
    data class Location(
        val point: Point,
    ) : Formula

    data class Relative(
        val delta: Point,
        val other: String,
    ) : Formula

    data class Between(
        val start: String,
        val end: String,
    ) : Formula
}

// Solve:  m x = b  for x
private fun solve(m: Array<IntArray>, b: IntArray) {
    val columns = m[0].size
    val rows = m.size
    require(rows == b.size)

    // Calculate and divide by row GCD
    fun normalize(r: Int, c: Int) {
        var gcd = b[r]
        for (c in 0..<columns) {
            gcd = gcd(gcd, m[r][c])
        }

        if (gcd == 0) return

        // Normalize sign to the diagonal value sign.
        if (m[r][c] < 0 && gcd > 0) {
            gcd = -gcd
        }

        if (gcd != 1) {
            b[r] /= gcd
            for (c in 0..<columns) {
                m[r][c] /= gcd
            }
        }
    }

    // Check if a row swap is required because of a zero-value in current diagonal.
    fun checkSwap(t: Int, c: Int): Boolean {
        // No need to swap.
        if (m[t][c] != 0) return true

        // Swap rows with a later, non-zero, row.
        for (r in t + 1..<rows) {
            if (m[r][c] != 0) {
                val bTmp = b[t]
                b[t] = b[r]
                b[r] = bTmp

                val mTmp = m[t]
                m[t] = m[r]
                m[r] = mTmp

                return true
            }
        }

        // Couldn't swap with anything.
        return false
    }

    // Subtract row 't' from row 'r' using GCD at column 'c'.
    fun subtract(t: Int, r: Int, c: Int) {
        val diag = m[t][c]
        if (diag == 0) return

        val gcd = gcd(diag, m[r][c])
        val u = diag / gcd
        val v = m[r][c] / gcd

        b[r] = b[r] * u - b[t] * v
        for (c in 0..<columns) {
            m[r][c] = m[r][c] * u - m[t][c] * v
        }
    }

    for (r in 0..<rows) normalize(r, r)

    var t = 0
    for (c in 0..<columns) {
        if (t >= rows) break
        if (!checkSwap(t, c)) {
            continue
        }
        for (r in 0..<rows) {
            if (r != t) {
                subtract(t, r, c)
                normalize(r, c)
            }
        }
        t++
    }
}
