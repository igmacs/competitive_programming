package aoc

object Day05 : Day {
    override val number = 5

    val actions =
        (0..9).associate {
            "[$it]" to
                { s: String -> s.trimStart('0') + it.toString() }
        } +
            (0..9).associate {
                "[*$it]" to
                    { s -> (s.toInt() * it).toString() }
            } +
            (0..9).associate {
                "[/$it]" to
                    { s -> (s.toInt() / it).toString() }
            } +
            (0..9).flatMap { n ->
                (0..9).map { m ->
                    "[$n->$m]" to
                        { s -> s.replace(n.toString(), m.toString()) }
                }
            } +
            ("[oct]" to { s -> Integer.toString(s.toInt(), 8) }) +
            ("[bksp]" to { s -> (s.toInt() / 10).toString() })

    override fun part1(input: List<String>): String {
        val buttons =
            input[0]
                .split(" ")
                .map { b -> actions[b] }
                .filterNotNull()

        val reachable = mutableSetOf<String>("0")
        var last = reachable
        repeat(3) {
            val new = mutableSetOf<String>()
            for (button in buttons) {
                for (n in last) {
                    val m = button.invoke(n)
                    if (!reachable.contains(m)) {
                        new.add(m)
                    }
                }
            }
            reachable += new
            last = new
        }

        return reachable.map { it.toInt() }.sum().toString()
    }

    override fun part2(input: List<String>): String {
        val buttons =
            input[0]
                .split(" ")
                .map { b -> actions[b] }
                .filterNotNull()

        val reachable = mutableSetOf<String>("0")
        var last = reachable
        while (last.size > 0) {
            val new = mutableSetOf<String>()
            for (button in buttons) {
                for (n in last) {
                    val m = button.invoke(n)
                    if (m.length <= 4 && !reachable.contains(m)) {
                        new.add(m)
                    }
                }
            }
            reachable += new
            last = new
        }

        return reachable.map { it.toInt() }.sum().toString()
    }
}
