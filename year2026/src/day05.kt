@file:Suppress("PackageDirectoryMismatch")

package aoc.year2026.day05

import aoc.run

const val SAMPLE1 = """
[9] [*9] [/2] [1->9] [oct] [bksp]
"""

const val SAMPLE2 = SAMPLE1

suspend fun main() = run(
    part1 = ::part1, sample1 = SAMPLE1, expected1 = "4268",
    part2 = ::part2, sample2 = SAMPLE2, expected2 = "35332647",
)

sealed interface Button {
    fun press(value: String): String

    object Bksp : Button {
        override fun press(value: String): String {
            return value.dropLast(1).ifEmpty { "0" }
        }
    }

    object Oct : Button {
        override fun press(value: String): String {
            return value.toLong().toString(radix = 8)
        }
    }

    class Multiply(val multiple: Long) : Button {
        override fun press(value: String): String {
            return (value.toLong() * multiple).toString()
        }
    }

    class Divide(val denominator: Long) : Button {
        override fun press(value: String): String {
            return (value.toLong() / denominator).toString()
        }
    }

    class Convert(val from: Char, val to: Char) : Button {
        override fun press(value: String): String {
            return value.replace(from, to)
        }
    }

    class Add(val digit: Char) : Button {
        override fun press(value: String): String {
            return when (value) {
                "0" -> digit.toString()
                else -> value + digit
            }
        }
    }
}

private fun String.toButton(): Button = when {
    this == "bksp" -> Button.Bksp
    this == "oct" -> Button.Oct
    this[0] == '*' -> Button.Multiply(this.drop(1).toLong())
    this[0] == '/' -> Button.Divide(this.drop(1).toLong())

    "->" in this -> Button.Convert(
        substringBefore('-').single(),
        substringAfter('>').single()
    )

    else -> Button.Add(single())
}

private fun part1(input: String): String {
    val buttons = input.trim().split(" ")
        .map { it.drop(1).dropLast(1) }
        .map { it.toButton() }

    fun recursive(current: String, layer: Int, possible: MutableSet<String>) {
        if (!possible.add(current)) return // Only unique *nodes*, not unique *paths*!

        if (layer < 3) {
            for (button in buttons) {
                recursive(button.press(current), layer + 1, possible)
            }
        }
    }

    val possible = buildSet {
        recursive("0", layer = 0, possible = this)
    }

    return possible.sumOf { it.toLong() }.toString()
}

private fun part2(input: String): String {
    val buttons = input.trim().split(" ")
        .map { it.drop(1).dropLast(1) }
        .map { it.toButton() }


    fun recursive(current: String, possible: MutableSet<String>) {
        if (!possible.add(current)) return // Only unique *nodes*, not unique *paths*!

        for (button in buttons) {
            val next = button.press(current)
            if (next.length > 4) continue

            recursive(next, possible)
        }
    }

    val possible = buildSet {
        recursive("0", this)
    }

    return possible.sumOf { it.toLong() }.toString()
}
