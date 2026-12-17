@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day10

import aoc.run
import utils.grid2d.*

const val SAMPLE1 = """
###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "48384",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "11424",
)

private fun parseRegions(input: String): List<List<Grid<Char>>> {
    return buildList {
        for (region in input.trim().split("\n\n")) {
            val lines = region.trim().lines()
            val dividers = lines[0].indices.filter { c -> lines.all { it[c] == '#' } }

            add(dividers.windowed(2).map { [start, end] ->
                Grid(lines.map { it.substring(start, end + 1).toList() })
            })
        }
    }
}

private fun part1(input: String): String {
    var product = 1L
    for (grids in parseRegions(input)) {
        product *= grids.sumOf { solvePath(it).size.toLong() }
    }
    return product.toString()
}

private fun part2(input: String): String {
    var product = 1L
    for (grids in parseRegions(input)) {
        product *= solveBroadcast(grids).size
    }
    return product.toString()
}

private fun solvePath(grid: Grid<Char>): List<Direction> {
    val end = grid.points.single { grid[it] == 'S' }
    return search(
        grid.points.single { grid[it] == '@' },
        distance = { Point.manhattan(it, end) },
        neighbors = { Direction.entries.map { it to 1 } },
        next = { p, d -> p.move(d).takeIf { grid[it] != '#' } },
    )
}

private fun solveBroadcast(grids: List<Grid<Char>>): List<Direction> {
    class State(
        val location: Point,
        val remaining: List<Direction>,
        val grid: Grid<Char>,
    ) {
        override fun equals(other: Any?): Boolean {
            return other is State && other.location == location
        }

        override fun hashCode(): Int {
            return location.hashCode()
        }
    }

    val states = grids.map { grid ->
        State(
            location = grid.points.single { grid[it] == '@' },
            remaining = solvePath(grid).reversed(),
            grid = grid,
        )
    }

    return search(
        states,
        distance = { states -> states.maxOf { it.remaining.size }.toLong() },
        neighbors = { Direction.entries.map { it to 1 } },
        next = { states, direction ->
            states.map {
                val move = it.location.move(direction)
                if (it.grid[move] == '#') {
                    it
                } else {
                    val remaining = if (it.remaining.lastOrNull() == direction) {
                        it.remaining.dropLast(1)
                    } else {
                        it.remaining + direction.opposite()
                    }
                    State(move, remaining, it.grid)
                }
            }
        },
    )
}

fun <N, E> search(
    start: N,
    distance: (N) -> Long,
    neighbors: (N) -> List<Pair<E, Long>>,
    next: (N, E) -> N?,
): List<E> {
    class SearchNode(
        val node: N,
        val path: List<E>,
        val cost: Long,
    ) : Comparable<SearchNode> {
        val distance: Long = distance(node)
        override fun compareTo(other: SearchNode): Int =
            compareValues(this.cost + this.distance, other.cost + other.distance)
    }

    val visited = mutableMapOf<N, SearchNode>()

    val queue = java.util.PriorityQueue<SearchNode>()
    queue.add(SearchNode(start, listOf(), 0L))
    while (queue.isNotEmpty()) {
        val current = queue.poll()
        if (current.distance == 0L) {
            return current.path
        }

        val neighbors = neighbors(current.node).mapNotNull { [edge, cost] ->
            val next = next(current.node, edge) ?: return@mapNotNull null
            SearchNode(next, current.path + edge, current.cost + cost)
        }
        for (next in neighbors) {
            val existing = visited[next.node]
            if (existing != null) {
                if (next.cost >= existing.cost) continue
                queue.remove(existing)
            }

            visited[next.node] = next
            queue.add(next)
        }
    }

    error("!")
}
