@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day12

import aoc.run
import utils.grid2d.Direction
import utils.grid2d.Grid
import utils.grid2d.MutableGrid
import utils.grid2d.Point
import utils.grid2d.adjacent
import utils.grid2d.contains
import utils.grid2d.get
import utils.grid2d.move
import utils.grid2d.opposite
import utils.grid2d.set

const val SAMPLE1 = """
Room "T":

92tt9
2929t
TTt2T
ttt29
99t9t

##.##
##..#
..#..
#...#
##.##


Room "t":

t9tt9
9t2tt
t9t9t
tt22t
9tt29

##.##
##..#
..#..
#..##
##.##


Room "9":

92229
ttt9t
t2ttt
t9t29
9tt9t

##.##
###.#
..#..
#.###
##.##


Room "2":

92299
222t2
222t2
9t222
29229

##.##
#..##
..#..
##..#
##.##
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "19472200",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "",
)

private fun part1(input: String): String {
    val rooms = parse(input)

    val mundanePaths = rooms.mapValues { it.value.solveMundane() }
    var recursivePaths = rooms.mapValues { it.value.solveRecursive(mundanePaths) }
    repeat(8) {
        recursivePaths = rooms.mapValues { it.value.solveRecursive(recursivePaths) }
    }

    return recursivePaths['T']!!
        .get(Direction.East).orEmpty().single { it.end == Direction.West }
        .cost.toString()
}

private fun part2(input: String): String {
    return ""
}

private class Room(
    val name: Char,
    val recursive: Grid<Char>,
    val mundane: Grid<Char>,
) {
    // From inspecting the sample and input,
    // there is only a single opening on each side of each room.
    // ??? Solve each room in mundane mode and use that during recursive mode.

    data class Path(
        val start: Direction,
        val end: Direction,
        val cost: Long,
    )

    fun solveMundane(): Map<Direction, Set<Path>> {
        val entrances = Direction.entries.associateWith {
            when (it) {
                Direction.North -> Point(mundane.row(mundane.ySpan.last).indexOf('.'), y = mundane.ySpan.last)
                Direction.East -> Point(x = mundane.xSpan.last, mundane.column(mundane.xSpan.last).indexOf('.'))
                Direction.South -> Point(mundane.row(0).indexOf('.'), y = 0)
                Direction.West -> Point(x = 0, mundane.column(0).indexOf('.'))
            }
        }

        val paths = mutableMapOf<Direction, Set<Path>>()
        for (start in Direction.entries) {
            val costs = MutableGrid(mundane.xSpan.last + 1, mundane.ySpan.last + 1) { _, _ -> -1L }
            val first = entrances.getValue(start)

            val queue = ArrayDeque<Point>()
            queue.add(first)
            while (queue.isNotEmpty()) {
                val next = queue.removeFirst()
                val cost = costs.adjacent(next)
                    .map { costs[it] }
                    .filter { it != -1L }
                    .minOrNull() ?: -1L
                costs[next] = cost + 1L

                queue.addAll(
                    mundane.adjacent(next)
                        .filter { mundane[it] != '#' && costs[it] == -1L }
                )
            }

            paths[start] = buildSet {
                for ([end, point] in entrances) {
                    val cost = costs[point]
                    if (cost > 0) {
                        add(Path(start, end, cost))
                    }
                }
            }
        }

        return paths
    }

    fun solveRecursive(gridPaths: Map<Char, Map<Direction, Set<Path>>>): Map<Direction, Set<Path>> {
        data class Location(val point: Point, val side: Direction)

        fun Grid<Char>.adjacent(location: Location): List<Pair<Location, Long>> = buildList {
            val paths = gridPaths[this@adjacent[location.point]]?.get(location.side).orEmpty()
            for ((val end, val cost) in paths) {
                add(Location(location.point, end) to cost)
            }

            val adjacent = location.point.move(location.side)
            if (adjacent in this@adjacent) {
                add(Location(adjacent, location.side.opposite()) to 1L)
            }
        }

        val entrances = Direction.entries.associateWith {
            when (it) {
                Direction.North -> Location(
                    point = Point(x = recursive.xSpan.last / 2, y = recursive.ySpan.last),
                    side = Direction.North
                )

                Direction.East -> Location(
                    point = Point(x = recursive.xSpan.last, y = recursive.ySpan.last / 2),
                    side = Direction.East
                )

                Direction.South -> Location(
                    point = Point(x = recursive.xSpan.last / 2, y = 0),
                    side = Direction.South
                )

                Direction.West -> Location(
                    point = Point(x = 0, y = recursive.ySpan.last / 2),
                    side = Direction.West
                )
            }
        }

        val paths = mutableMapOf<Direction, Set<Path>>()
        for (start in Direction.entries) {
            val costs = mutableMapOf<Location, Long>()
            val queue = ArrayDeque<Pair<Location, Long>>()

            val first = entrances.getValue(start)
            costs[first] = 0L
            queue.add(first to 0L)

            while (queue.isNotEmpty()) {
                val [current, cost] = queue.removeFirst()

                val adjacent = recursive.adjacent(current)
                for ([next, pathCost] in adjacent) {
                    val nextCost = cost + pathCost
                    val existingCost = costs[next]
                    if (existingCost == null || nextCost < existingCost) {
                        costs[next] = nextCost
                        queue.add(next to nextCost)
                    }
                }
            }

            paths[start] = buildSet {
                for ([end, location] in entrances) {
                    val cost = costs[location]
                    if (cost != null && cost != 0L) {
                        add(Path(start, end, cost))
                    }
                }
            }
        }

        return paths
    }
}

private fun parse(lines: String): Map<Char, Room> {
    val rooms = lines.trim().split("\n\n\n")
    return buildMap {
        for (room in rooms) {
            val [nameLine, recursive, mundane] = room.split("\n\n")
            val name = nameLine.substringAfter("\"").substringBefore("\"").single()
            put(
                name,
                Room(
                    name = name,
                    recursive = Grid(recursive, reversed = true),
                    mundane = Grid(mundane, reversed = true)
                )
            )
        }
    }
}