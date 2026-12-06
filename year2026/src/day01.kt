@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day01

import aoc.run

const val SAMPLE1 = """
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "186276",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "193050",
)

private fun part1(input: String): String {
    val items = input.trim().lines().map { it.toInt() }
    val itemCounts = items.groupingBy { it }.eachCount()
    val itemsSorted = itemCounts.entries.sortedByDescending { it.value }
    return (itemsSorted[0].key * itemsSorted[1].key * itemsSorted[2].key).toString()
}

private fun part2(input: String): String {
    val items = input.trim().lines().map { it.toInt() }
    val itemCounts = items.groupingBy { it }.eachCount()
    val itemsSorted = itemCounts.entries.sortedBy { it.value }
    return (itemsSorted[0].key * itemsSorted[1].key * itemsSorted[2].key).toString()
}
