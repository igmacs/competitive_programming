package aoc

object Day04 : Day {
    override val number = 4

    fun part1Each(code: String): Int {
        for (n in 1 until code.length) {
            var valid = true
            for (i in 0 until n) {
                val colors = code.slice(i until code.length step n).toSet()
                if (colors.size > 2 || colors.size==2 && !colors.contains('?')) {
                    valid = false
                }
            }
            if (valid) {
                return n
            }
        }
        return code.length
    }

    override fun part1(input: List<String>): String {
        var total = 0
        for (code in input) {
            total += part1Each(code)
        }
        return total.toString()
    }

    override fun part2(input: List<String>): String {
        val code = input.joinToString(separator="")
        return part1Each(code).toString()
    }

}
