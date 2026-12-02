package aoc

interface Day {
    val number: Int

    fun part1(input: List<String>): String

    fun part2(input: List<String>): String
}
