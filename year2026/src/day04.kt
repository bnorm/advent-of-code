@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day04

import aoc.run

const val SAMPLE1 = """
rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
"""

const val SAMPLE2 = """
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
"""

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "16",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "16",
)

private fun part1(input: String): String {
    val barcodes = input.trim().lines().map { it.toList() }
    return countInstructions(barcodes)
}

private fun part2(input: String): String {
    val barcode = input.trim().lines().joinToString("").toList()
    return countInstructions(listOf(barcode))
}

private fun countInstructions(barcodes: List<List<Char>>): String {
    var total = 0

    for (barcode in barcodes) {
        count@ for (count in 1..barcode.size) {
            val instructions = CharArray(count) { '?' }
            for ((i, ch) in barcode.withIndex()) {
                if (ch == '?') continue //
                when (instructions[i % count]) {
                    ch -> continue // Already matches.
                    '?' -> instructions[i % count] = ch // Not yet set.
                    else -> continue@count // Mismatch so impossible.
                }
            }

            total += count
            break
        }
    }

    return total.toString()
}
