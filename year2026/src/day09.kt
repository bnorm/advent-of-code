@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day09

import aoc.run
import utils.grid2d.Direction
import utils.grid2d.Grid
import utils.grid2d.MutableGrid
import utils.grid2d.Point
import utils.grid2d.contains
import utils.grid2d.get
import utils.grid2d.move
import utils.grid2d.points
import utils.grid2d.set

const val SAMPLE1 = """
..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "1853455",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "2663193",
)

private fun part1(input: String): String {
    val board = MutableGrid(input, reversed = true)
    solveBasic(board)
    return cost(board).toString()
}

private fun part2(input: String): String {
    val board = MutableGrid(input, reversed = true)
    // TODO DFS takes too long to solve
    val result = solveAdvanced(board)
    return cost(result).toString()
}

private fun connectable(direction: Direction, trace: Char): Boolean {
    if (trace == '.') return true
    return connected(direction, trace)
}

private fun connected(direction: Direction, trace: Char): Boolean {
    return when (direction) {
        Direction.North -> trace == 'F' || trace == '7' || trace == '|'
        Direction.East -> trace == 'J' || trace == '7' || trace == '-'
        Direction.South -> trace == 'J' || trace == 'L' || trace == '|'
        Direction.West -> trace == 'F' || trace == 'L' || trace == '-'
    }
}

private fun solveBasic(board: MutableGrid<Char>) {
    var modified = true
    while (modified) {
        modified = false

        for (point in board.points) {
            if (board[point] != '.') continue

            var options = Direction.entries.filterTo(mutableSetOf()) {
                val adjacent = point.move(it)
                adjacent in board && connectable(it, board[adjacent])
            }
            if (options.size > 2) {
                options = options.filterTo(mutableSetOf()) { board[point.move(it)] != '.' }
            }

            val trace = when (options) {
                setOf(Direction.North, Direction.East) -> 'L'
                setOf(Direction.South, Direction.East) -> 'F'
                setOf(Direction.South, Direction.West) -> '7'
                setOf(Direction.North, Direction.West) -> 'J'
                setOf(Direction.North, Direction.South) -> '|'
                setOf(Direction.East, Direction.West) -> '-'
                else -> '.'
            }

            if (trace != '.') {
                modified = true
                board[point] = trace
            }
        }
    }
}

private fun cost(board: Grid<Char>): Long {
    var sum = 0L
    for ([yIndex, y] in board.ySpan.reversed().withIndex()) {
        for ([xIndex, x] in board.xSpan.withIndex()) {
            sum += when (board[x, y]) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            } * (1L + yIndex + xIndex * 1000)
        }
    }
    return sum
}

private fun Grid<Char>.copy(): MutableGrid<Char> =
    MutableGrid(xSpan.last + 1, ySpan.last + 1) { x, y -> this[x, y] }

private class Checkpoint(
    val board: Grid<Char>,
    val current: Point,
    val direction: Direction,
) {
    init {
        require(current.move(direction) in board)
    }

    fun next(): Point {
        return current.move(direction)
    }

    fun isSolved(): Boolean {
        if (!board.points.all { board[it] != '.' }) return false

        val impossible = board.points.count { board[it] == '#' }
        val visited = mutableSetOf<Point>()
        Checkpoint(board, Point.ZERO, Direction.North).follow(visited)
        return visited.count() == (board.xSpan.last + 1) * (board.ySpan.last + 1) - impossible
    }

    fun follow(visited: MutableSet<Point>? = null): Checkpoint {
        var direction = direction
        var current = current
        var next = current.move(direction)
        visited?.add(current)

        while (next != Point.ZERO) {
            direction = when (val trace = board[next]) {
                '.' -> break

                '-' -> when (direction) {
                    Direction.East -> Direction.East
                    Direction.West -> Direction.West
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                '|' -> when (direction) {
                    Direction.North -> Direction.North
                    Direction.South -> Direction.South
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                'F' -> when (direction) {
                    Direction.North -> Direction.East
                    Direction.West -> Direction.South
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                '7' -> when (direction) {
                    Direction.North -> Direction.West
                    Direction.East -> Direction.South
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                'L' -> when (direction) {
                    Direction.South -> Direction.East
                    Direction.West -> Direction.North
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                'J' -> when (direction) {
                    Direction.South -> Direction.West
                    Direction.East -> Direction.North
                    else -> error(
                        "impossible direction: $current,$direction -> $next='$trace'"
                    )
                }

                else -> error("Unknown trace: '$trace'")
            }

            current = next
            next = current.move(direction)
            visited?.add(current)
        }
        return Checkpoint(board, current, direction)
    }

    fun copy(point: Point, trace: Char): Checkpoint {
        val board = board.copy()
        board[point] = trace
        solveBasic(board)
        return Checkpoint(board, current, direction).follow()
    }
}

private fun solveAdvanced(board: Grid<Char>): Grid<Char> {
    val queue = ArrayDeque<Checkpoint>()
    val copy = board.copy()
    solveBasic(copy)
    queue.add(Checkpoint(copy, Point.ZERO, Direction.North).follow())

    while (queue.isNotEmpty()) {
        val checkpoint = queue.removeLast()
        val next = checkpoint.next()
        if (next == Point.ZERO) {
            if (checkpoint.isSolved()) {
                // Fully solved!
                return checkpoint.board
            } else {
                // Looped back on itself.
                continue
            }
        }

        fun isValid(from: Point, trace: Char): Boolean {
            fun connectable(direction: Direction): Boolean {
                val next = from.move(direction)
                return next in checkpoint.board && connectable(direction, checkpoint.board[next])
            }

            fun connected(direction: Direction): Boolean {
                val next = from.move(direction)
                return next in checkpoint.board && connected(direction, checkpoint.board[next])
            }

            return when (trace) {
                '-' -> connectable(Direction.East) && connectable(Direction.West) &&
                        !connected(Direction.North) && !connected(Direction.South)

                '|' -> connectable(Direction.North) && connectable(Direction.South) &&
                        !connected(Direction.East) && !connected(Direction.West)

                'F' -> connectable(Direction.East) && connectable(Direction.South) &&
                        !connected(Direction.West) && !connected(Direction.North)

                '7' -> connectable(Direction.South) && connectable(Direction.West) &&
                        !connected(Direction.North) && !connected(Direction.East)

                'L' -> connectable(Direction.North) && connectable(Direction.East) &&
                        !connected(Direction.South) && !connected(Direction.West)

                'J' -> connectable(Direction.West) && connectable(Direction.North) &&
                        !connected(Direction.East) && !connected(Direction.South)

                else -> error("unknown trace: $trace")
            }
        }

        when (checkpoint.direction) {
            Direction.North -> {
                if (isValid(next, '7')) queue.addLast(checkpoint.copy(next, '7'))
                if (isValid(next, '|')) queue.addLast(checkpoint.copy(next, '|'))
                if (isValid(next, 'F')) queue.addLast(checkpoint.copy(next, 'F'))
            }

            Direction.East -> {
                if (isValid(next, 'J')) queue.addLast(checkpoint.copy(next, 'J'))
                if (isValid(next, '-')) queue.addLast(checkpoint.copy(next, '-'))
                if (isValid(next, '7')) queue.addLast(checkpoint.copy(next, '7'))
            }

            Direction.South -> {
                if (isValid(next, 'L')) queue.addLast(checkpoint.copy(next, 'L'))
                if (isValid(next, '|')) queue.addLast(checkpoint.copy(next, '|'))
                if (isValid(next, 'J')) queue.addLast(checkpoint.copy(next, 'J'))
            }

            Direction.West -> {
                if (isValid(next, 'F')) queue.addLast(checkpoint.copy(next, 'F'))
                if (isValid(next, '-')) queue.addLast(checkpoint.copy(next, '-'))
                if (isValid(next, 'L')) queue.addLast(checkpoint.copy(next, 'L'))
            }
        }
    }

    error("unsolvable")
}

private fun Grid<Char>.print() {
    for (y in this.ySpan.reversed()) {
        for (x in this.xSpan) {
            print(this[x, y])
        }
        println()
    }
    println()
}
