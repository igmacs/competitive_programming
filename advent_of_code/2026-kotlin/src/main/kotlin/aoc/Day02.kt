package aoc

object Day02 : Day {
    val cycleIdx =
        mapOf(
            'r' to 0,
            'o' to 1,
            'y' to 2,
            'g' to 3,
            'b' to 4,
            'v' to 5,
        )

    override val number = 2

    override fun part1(input: List<String>): String {
        val program = input[0]

        var distance = 0
        var current = 0
        for (c in program) {
            val new = cycleIdx.getValue(c)
            val dist = 6 - (current - new).mod(6)
            distance += dist
            current = new
        }
        return distance.toString()
    }

    override fun part2(input: List<String>): String {
        val program = input[0]
        val counter = mutableMapOf<Char, Int>()
        for (c in program) {
            counter[c] = (counter[c] ?: 0) + 1
        }

        val fullHops =
            counter
                .apply { put('r', (get('r') ?: 0) + 1) }
                .values
                .map { (it - 1) * 6 }
                .sum()

        val smallerHops =
            counter
                .keys
                .mapTo(mutableListOf()) { cycleIdx.getValue(it) }
                .apply {
                    remove(0)
                    add(6)
                }.sortedDescending()
                .windowed(2, 1)
                .map { (a, b) -> (b - a).mod(6) }
                .sum()

        return (fullHops + smallerHops).toString()
    }
}
