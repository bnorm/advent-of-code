@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day11

import aoc.run

const val SAMPLE1 = """
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "3545",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "40",
)

private fun part1(input: String): String {
    val instructions = parse(input)
    val acc = instructions.fold(2026L) { acc, instruction -> instruction.compute(acc) }
    return acc.toString()
}

private fun part2(input: String): String {
    val instructions = parse(input)
    println(instructions.size)
    var index = 0
    val acc = instructions.foldRight(listOf(2026L..2026L)) { instruction, acc ->
        val step = acc.flatMap { instruction.reverse(it) }.merge()
        println(instruction)
        println("${++index}: ${step.size}")
        step
    }
    return acc.sumOf { it.last - it.first + 1L }.toString()
}

private enum class Condition {
    LessThan {
        override fun check(acc: Long, pivot: Long): Boolean {
            return acc < pivot
        }
    },
    GreaterThan {
        override fun check(acc: Long, pivot: Long): Boolean {
            return acc > pivot
        }
    },
    ;

    abstract fun check(acc: Long, pivot: Long): Boolean
}

private sealed class Instruction {
    abstract fun compute(acc: Long): Long
    abstract fun reverse(acc: LongRange): List<LongRange>

    data class Addition(
        private val value: Long,
        private val operation: Condition?,
        private val pivot: Long,
    ) : Instruction() {
        override fun compute(acc: Long): Long {
            return if (operation == null || operation.check(acc, pivot)) {
                acc + value
            } else {
                acc
            }
        }

        override fun reverse(acc: LongRange): List<LongRange> {
            val shifted = acc.first - value..acc.last - value
            if (operation == null) return listOf(shifted)

            return buildList {
                val firstMatch = compute(acc.first) == acc.first
                val lastMatch = compute(acc.last) == acc.last
                if (firstMatch && lastMatch) {
                    add(acc)
                } else {
                    if (firstMatch) {
                        add(acc.first..(maxOf(acc.first, pivot - 1)))
                    } else if (lastMatch) {
                        add((minOf(acc.last, pivot + 1))..acc.last)
                    }
                }

                val firstComputed = compute(shifted.first) == acc.first
                val lastComputed = compute(shifted.last) == acc.last
                if (firstComputed && lastComputed) {
                    add(shifted)
                } else {
                    if (firstComputed) {
                        add(shifted.first..(maxOf(shifted.first, pivot - 1)))
                    } else if (lastComputed) {
                        add((minOf(shifted.last, pivot + 1))..shifted.last)
                    }
                }
            }
        }
    }

    data class Subtraction(
        private val value: Long,
        private val operation: Condition?,
        private val pivot: Long,
    ) : Instruction() {
        override fun compute(acc: Long): Long {
            return if (operation == null || operation.check(acc, pivot)) {
                value - acc
            } else {
                acc
            }
        }

        override fun reverse(acc: LongRange): List<LongRange> {
            val shifted = value - acc.last..value - acc.first
            if (operation == null) return listOf(shifted)

            return buildList {
                val firstMatch = compute(acc.first) == acc.first
                val lastMatch = compute(acc.last) == acc.last
                if (firstMatch && lastMatch) {
                    add(acc)
                } else {
                    if (firstMatch) {
                        add(acc.first..(maxOf(acc.first, pivot - 1)))
                    } else if (lastMatch) {
                        add((minOf(acc.last, pivot + 1))..acc.last)
                    }
                }

                val firstComputed = compute(shifted.first) == acc.last
                val lastComputed = compute(shifted.last) == acc.first
                if (firstComputed && lastComputed) {
                    add(shifted)
                } else {
                    if (firstComputed) {
                        add(shifted.first..(maxOf(shifted.first, pivot - 1)))
                    } else if (lastComputed) {
                        add((minOf(shifted.last, pivot + 1))..shifted.last)
                    }
                }
            }
        }
    }
}

private fun parse(input: String): List<Instruction> {
    val lines = input.trim().lines()
    return buildList {
        for (line in lines) {
            val split = line.split(" if ")

            val [condition, pivot] = if (split.size > 1) {
                if (split[1].contains(" < ")) {
                    val pivot = split[1].substringAfter(" < ").toLong()
                    Condition.LessThan to pivot
                } else {
                    val pivot = split[1].substringAfter(" > ").toLong()
                    Condition.GreaterThan to pivot
                }
            } else {
                null to 0L
            }

            val instruction = if (split[0].contains(" + ")) {
                val value = split[0].substringAfter(" + ").toLong()
                Instruction.Addition(value, condition, pivot)
            } else {
                val value = split[0].substringAfter(" = ").substringBefore(" - ").toLong()
                Instruction.Subtraction(value, condition, pivot)
            }

            add(instruction)
        }
    }
}

fun List<LongRange>.merge(): List<LongRange> {
    if (size <= 1) return this
    val sorted = this.sortedBy { it.first }
    return buildList {
        val iter = sorted.iterator()
        var current = iter.next()
        while (iter.hasNext()) {
            val next = iter.next()
            if (current.last == next.first - 1) {
                current = current.first..next.last
            } else {
                add(current)
                current = next
            }
        }
        add(current)
    }
}
