@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day06

import aoc.run
import utils.grid2d.Direction
import utils.grid2d.Grid
import utils.grid2d.MutableGrid
import utils.grid2d.Point
import utils.grid2d.adjacent
import utils.grid2d.get
import utils.grid2d.move
import utils.grid2d.points
import utils.grid2d.reverse
import utils.grid2d.rotate
import utils.grid2d.set
import utils.grid2d.turnLeft
import utils.grid2d.turnRight

const val SAMPLE1 = """
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "6",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "?",
)

private fun part1(input: String): String {
    val connections = parseAllConnections(input)
    val grid = buildGrid(connections)

    return grid[(grid.xSpan.last + 1) / 2, (grid.ySpan.last + 1) / 2].toString()
}

private fun part2(input: String): String {
    val connections = parseAllConnections(input)
    val grid = buildGrid(connections)

    val p = grid.align2026()
    if (p != null) return "${p.x},${p.y}"
    return "?"
}

private fun parseAllConnections(input: String): Map<Int, MutableSet<Int>> {
    val connections = buildMap {
        for (line in input.trim().lines()) {
            val id = line.substringBefore('-').toInt()
            val connected = line.substringAfter('-').split(',').map { it.toInt() }

            getOrPut(id) { mutableSetOf() }.addAll(connected)
            for (other in connected) {
                getOrPut(other) { mutableSetOf() }.add(id)
            }
        }
    }
    return connections
}

private fun buildGrid(connections: Map<Int, Set<Int>>): Grid<Int> {
    val corners = connections.entries.filter { it.value.size == 2 }.mapTo(mutableSetOf()) { it.key }
    val sides = connections.entries.filter { it.value.size == 3 }.mapTo(mutableSetOf()) { it.key }

    require(corners.size == 4)

    val size = sides.size / 2 + 2 // sqrt + 2?
    val grid = MutableGrid(xSpan = size, ySpan = size) { _, _ -> -1 }

    var p = Point(0, 0)
    var max = p
    var direction = Direction.North

    val first = corners.first()
    corners.remove(first)
    grid[p] = first

    // Fill corners and sides in grid.
    repeat(4) {
        max = if (p.x > max.x || p.y > max.y) p else max
        span@ while (true) {
            val current = grid[p]
            val connected = connections.getValue(current)

            // Check sides
            for (id in connected) {
                if (sides.remove(id)) {
                    p = p.move(direction)
                    grid[p] = id
                    continue@span
                }
            }

            // Check corners
            for (id in connected) {
                if (corners.remove(id)) {
                    p = p.move(direction)
                    grid[p] = id
                    break@span
                }
            }

            require(corners.isEmpty() && sides.isEmpty()) { "!!! unfound connection for $current at $p" }
            break@span // Done with corners and sides.
        }
        direction = direction.turnRight()
    }

    // Fill middle of grid, one inset at a time.
    val remaining = connections.entries.filter { it.value.size == 4 }.mapTo(mutableSetOf()) { it.key }

    var inset = 1
    while (true) {
        p = Point(inset, inset)
        if (grid[p] != -1) break

        repeat(4) {
            while (grid[p] == -1) {
                val common = grid.adjacent(p)
                    .mapNotNull { connections[grid[it]] }
                    .reduce { a, b -> a.intersect(b) }
                    .filter { it in remaining }

                require(common.size == 1) { "!!! unexpected $common at $p" }

                val single = common.single()
                remaining.remove(single)
                grid[p] = single
                p = p.move(direction)
            }

            // Need to back up one and turn right.
            direction = direction.turnRight()
            direction = direction.turnRight()
            p = p.move(direction)
            direction = direction.turnLeft()
            p = p.move(direction)
        }

        inset++
    }

    return Grid(max.x + 1, max.y + 1) { x, y -> grid[x, y] }
}

private fun Grid<Int>.align2026(
    vec1: Point = Point(47, 30),
    vec2: Point = Point(29, 59),
    vec3: Point = Point(56, 35),
): Point? {
    repeat(4) { count ->
        val rotated = rotate(count)
        rotated.find2026(vec1, vec2, vec3)?.let { return it }
        rotated.reverse(xReverse = true, yReverse = true).find2026(vec1, vec2, vec3)?.let { return it }
    }
    return null
}

private fun Grid<Int>.find2026(vec1: Point, vec2: Point, vec3: Point): Point? {
    val p1 = points.find { this[it] == 1 } ?: return null
    val p2 = points.find { this[it] == 2 } ?: return null
    if (p1 - p2 != vec1 - vec2) return null

    val p3 = points.find { this[it] == 3 } ?: return null
    if (p1 - p3 != vec1 - vec3) return null

    val p2026 = points.find { this[it] == 2026 }!!
    return vec1 + p2026 - p1
}