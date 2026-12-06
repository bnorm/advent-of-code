@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day03

import aoc.run
import utils.grid2d.Grid
import utils.grid2d.Point
import utils.grid2d.contains
import utils.grid2d.get
import utils.grid2d.points

const val SAMPLE1 = """
#####
#####
#####
#####
#####
"""

const val SAMPLE2 = """
#######
#######
#######
#######
#######
#######
#######
"""

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "30",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "196",
)

private fun part1(input: String): String {
    val map = Grid(input.trim(), reversed = false)

    var squares = 0
    for (start in map.points) {
        if (map[start] != '#') continue

        for (dist in 1..minOf(map.xSpan.last - start.x, map.ySpan.last - start.y)) {
            if (
                map[start + Point(dist, 0)] == '#' &&
                map[start + Point(0, dist)] == '#' &&
                map[start + Point(dist, dist)] == '#'
            ) {
                squares++
            }
        }
    }

    return squares.toString()
}

private fun part2(input: String): String {
    val map = Grid(input.trim(), reversed = false)

    var squares = 0
    for (start in map.points) {
        if (map[start] != '#') continue

        for (x in 1..map.xSpan.last - start.x) {
            for (y in 0..map.ySpan.last - start.y) {
                var vec = Point(x, y)
                val n1 = start + vec
                if (n1 !in map || map[n1] != '#') continue

                vec = vec.rotateClockwise()
                val n2 = n1 + vec
                if (n2 !in map || map[n2] != '#') continue

                vec = vec.rotateClockwise()
                val n3 = n2 + vec
                if (n3 !in map || map[n3] != '#') continue

                squares++
            }
        }
    }

    return squares.toString()
}

fun Point.rotateClockwise() = Point(y, -x)
