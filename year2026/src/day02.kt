@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day02

import aoc.run

const val SAMPLE1 = """
obbvb
"""

const val SAMPLE2 = """
rybryb
"""

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "16",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "32",
)

private fun part1(input: String): String {
    val path = "roygbv"
    var distance = 0

    val program = input.trim().toList()
    for (next in program) {
        while (path[++distance % path.length] != next);
    }

    return distance.toString()
}

private fun part2(input: String): String {
    val path = "roygbv"
    var distance = 0

    val instructionCounts = input.trim().toList()
        .groupingBy { it }.eachCount()
        .toMutableMap()

    while (instructionCounts.isNotEmpty()) {
        val index = distance % path.length
        var best = index + path.length
        while (path[best % path.length] !in instructionCounts) {
            best--
        }

        distance += best - index
        val count = instructionCounts.remove(path[best % path.length])!!
        distance += path.length * (count - 1)
    }

    return distance.toString()
}
