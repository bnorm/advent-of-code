@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day07

import aoc.run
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
    val inputs = input.trim().lines().map { parse(it) }.associateBy { it.name }

    val memory = mutableMapOf<String, Point>()
    fun String.location(): Point = memory.getOrPut(this) {
        when (val input = inputs[this]) {
            is Input.Location -> Point(input.x, input.y)
            is Input.Relative -> input.other.location() + Point(input.x, input.y)
            is Input.Between -> (input.start.location() + input.end.location()) / 2
            else -> error("!")
        }
    }

    return "SHOVEL".location().let { "${it.x},${it.y}" }
}

private fun part2(input: String): String {
    val expandedLines = input.trim().lines()
        .map { parse(it) }
        .flatMap { it.expand() }
        .groupBy { it.name }
        .toMutableMap()

    if ("X" !in expandedLines) return "?"

    val duplicateSets = mutableMapOf<Any, MutableSet<String>>()
    for ((name, start, middle) in expandedLines.values.flatten().filterIsInstance<Input.Projected>()) {
        duplicateSets.getOrPut(start to middle) { mutableSetOf() }.add(name)
    }
    for ((name, x, y, other) in expandedLines.values.flatten().filterIsInstance<Input.Relative>()) {
        duplicateSets.getOrPut(Triple(name, x, y)) { mutableSetOf() }.add(other)
    }

    val aliases = buildMap {
        for ((_, value) in duplicateSets) {
            for (name in value) {
                getOrPut(name) { mutableSetOf() }.addAll(value)
            }
        }
    }.mapValues { it.value.joinToString("") }

    val inputs = buildList {
        for (i in expandedLines.values.flatten()) {
            val name = aliases[i.name] ?: i.name

            when (i) {
                is Input.Location -> {
                    add(Input.Location(name, i.x, i.y))
                }

                is Input.Relative -> {
                    val alias = aliases[i.other] ?: i.other
                    add(Input.Relative(name, i.x, i.y, alias))
                }

                is Input.Between -> {
                    val start = aliases[i.start] ?: i.start
                    val end = aliases[i.end] ?: i.end
                    add(Input.Between(name, start, end))
                }

                is Input.Projected -> {
                    val start = aliases[i.start] ?: i.start
                    val middle = aliases[i.middle] ?: i.middle
                    add(Input.Between(name, start, middle))
                }
            }
        }
    }

    val solved = mutableMapOf<String, Point>()
    val queue = ArrayDeque(inputs)
    println(queue.size)
    while ("X" !in solved) {
        val start = queue.size
        repeat(start) {
            val item = queue.removeFirst()
            if (item.name in solved) return@repeat

            when (item) {
                is Input.Location -> {
                    solved[item.name] = Point(item.x, item.y)
                    return@repeat
                }

                is Input.Relative -> {
                    val result = solved[item.other]
                    if (result != null) {
                        solved[item.name] = result + Point(item.x, item.y)
                        return@repeat
                    }
                }

                is Input.Between -> {
                    val start = solved[item.start]
                    val end = solved[item.end]
                    if (start != null && end != null) {
                        solved[item.name] = (start + end) / 2
                        return@repeat
                    }
                }

                is Input.Projected -> {
                    val start = solved[item.start]
                    val middle = solved[item.middle]
                    if (start != null && middle != null) {
                        solved[item.name] = middle * 2 - start
                        return@repeat
                    }
                }
            }

            queue.addLast(item)
        }
        if (start == queue.size) {
            println(queue.size)
            for (i in queue) {
                println(i)
            }
            error("!")
        }
    }

    return solved["X"]?.let { "${it.x},${it.y}" } ?: "!"
}

private val LOCATION = """(?<name>[A-Z]+) is at (?<x>\d+),(?<y>\d+)""".toRegex()
private val RELATIVE = """(?<name>[A-Z]+) is (?<x>[+-]\d+),(?<y>[+-]\d+) from (?<other>[A-Z]+)""".toRegex()
private val BETWEEN = """(?<name>[A-Z]+) is between (?<start>[A-Z]+) and (?<end>[A-Z]+)""".toRegex()

sealed interface Input {
    val name: String

    data class Location(
        override val name: String,
        val x: Int,
        val y: Int,
    ) : Input

    data class Relative(
        override val name: String,
        val x: Int,
        val y: Int,
        val other: String,
    ) : Input

    data class Between(
        override val name: String,
        val start: String,
        val end: String,
    ) : Input

    data class Projected(
        override val name: String,
        val start: String,
        val middle: String,
    ) : Input
}

fun parse(line: String): Input {
    LOCATION.matchEntire(line)?.destructured?.let { (name, x, y) ->
        return Input.Location(name, x.toInt(), y.toInt())
    }
    RELATIVE.matchEntire(line)?.destructured?.let { (name, x, y, other) ->
        return Input.Relative(name, x.toInt(), y.toInt(), other)
    }
    BETWEEN.matchEntire(line)?.destructured?.let { (name, start, end) ->
        return Input.Between(name, start, end)
    }
    error("!")
}

fun Input.expand(): List<Input> {
    return when (this) {
        is Input.Location -> listOf(
            this
        )

        is Input.Relative -> listOf(
            this,
            Input.Relative(other, -x, -y, name)
        )

        is Input.Between -> listOf(
            this,
            Input.Projected(start, end, name),
            Input.Projected(end, start, name)
        )

        else -> error("!")
    }
}
