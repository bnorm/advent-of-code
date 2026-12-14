@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day08

import aoc.run
import kotlin.math.sqrt

const val SAMPLE1 = """
Seed: abcde
Password start: 60
Password length: 8
"""

const val SAMPLE2 = SAMPLE1

val PATTERN = """
Seed: (?<seed>[a-z]*)
Password start: (?<start>[0-9]*)
Password length: (?<length>[0-9]*)
""".trim().toRegex()

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "dceacbed",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "edebcaac",
)

private fun part1(input: String): String {
    val (seed, startStr, lengthStr) = PATTERN.matchEntire(input.trim())?.destructured ?: error("Invalid input $input")
    val start = startStr.toLong()
    val length = lengthStr.toInt()

    return getPassword(seed, start - 1, length)
//    var hash = seed
//    var n = 1
//    while (hash.length < start + length) {
//        hash += hash.substring(n - 1, n + n - 1).reversed()
//        n++
//    }
//
//    return hash.substring(start - 1, start + length - 1)
}

private fun part2(input: String): String {
    val (seed, startStr, lengthStr) = PATTERN.matchEntire(input.trim())?.destructured ?: error("Invalid input $input")
    val start = startStr.toLong() + 100_000_000_000_000
    val length = lengthStr.toInt()

    return getPassword(seed, start - 1, length)
}

fun getPassword(seed: String, start: Long, length: Int): String {
    if (start < seed.length) {
        val start = start.toInt()
        return seed.substring(start, start + length)
    }

    // hashLength = seed.length + n * (n + 1) / 2
    // hashLength >= start
    // start - seed.length + 1 = 1/2 * n^2 + 1/2 * n + 0
    // n = quadratic(a = 1/2, b = 1/2, c = seed.length - start)
    val n = (-1.0 / 2.0 + sqrt((1.0 / 4.0 - 2.0 * (seed.length - start)))).toLong()

    val nStart = seed.length + n * (n + 1) / 2
    val nEnd = nStart + n + 1

    val offset = nEnd - (start + length)
    if (offset >= 0) {
        return getPassword(seed, n + offset, length).reversed()
    } else {
        require(start < 1000) // Hopefully sufficiently small.

        var hash = seed
        var n = 1
        while (hash.length < start + length) {
            hash += hash.substring(n - 1, n + n - 1).reversed()
            n++
        }

        val start = start.toInt()
        return hash.substring(start, start + length)
    }
}
