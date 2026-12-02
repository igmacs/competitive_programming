package aoc

object Day01 : Day {
    override val number = 1

    override fun part1(input: List<String>): String {
        val counter = mutableMapOf<String, Int>()
        for (id in input) {
            counter.put(id, (counter.get(id) ?: 0) + 1)
        }
        return counter
            .toList()
            .sortedByDescending { it.second }
            .take(3)
            .map { it.first.toInt() }
            .reduce { acc, n -> acc * n }
            .toString()
    }

    override fun part2(input: List<String>): String {
        val counter = mutableMapOf<String, Int>()
        for (id in input) {
            counter.put(id, (counter.get(id) ?: 0) + 1)
        }
        return counter
            .toList()
            .sortedBy { it.second }
            .take(3)
            .map { it.first.toInt() }
            .reduce { acc, n -> acc * n }
            .toString()
    }
}
