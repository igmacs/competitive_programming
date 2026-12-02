package aoc

object DayRegistry {
    private val days: Map<Int, Day> = listOf(
        Day01,
        Day02,
        Day03,
        Day04,
        Day05,
        Day06,
        Day07,
        Day08,
        Day09,
        Day10,
        Day11,
        Day12,
        Day13,
        Day14,
        Day15,
        Day16,
        Day17,
        Day18,
        Day19,
        Day20,
        Day21,
        Day22,
        Day23,
        Day24,
        Day25,
    ).associateBy { it.number }

    fun get(day: Int): Day = days[day]
        ?: error("Day $day is not available. Choose a day from 1 to 25.")
}
