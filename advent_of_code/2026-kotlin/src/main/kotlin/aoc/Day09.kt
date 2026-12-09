package aoc

object Day09 : Day {
    override val number = 9

    private const val ALL_DIRECTIONS = 0b1111

    enum class Direction(
        val bit: Int,
        val vector: Pair<Int, Int>,
    ) {
        UP(1, Pair(-1, 0)),
        DOWN(2, Pair(1, 0)),
        LEFT(4, Pair(0, -1)),
        RIGHT(8, Pair(0, 1)),
        ;

        val opposite: Direction
            get() =
                when (this) {
                    UP -> DOWN
                    DOWN -> UP
                    LEFT -> RIGHT
                    RIGHT -> LEFT
                }
    }

    enum class Trace(
        val char: Char,
        val cost: Int,
        val bits: Int,
    ) {
        VERTICAL('|', 2, Direction.UP.bit or Direction.DOWN.bit),
        HORIZONTAL('-', 3, Direction.RIGHT.bit or Direction.LEFT.bit),
        RIGHT_DOWN('F', 5, Direction.RIGHT.bit or Direction.DOWN.bit),
        LEFT_DOWN('7', 7, Direction.LEFT.bit or Direction.DOWN.bit),
        RIGHT_UP('L', 11, Direction.RIGHT.bit or Direction.UP.bit),
        LEFT_UP('J', 13, Direction.LEFT.bit or Direction.UP.bit),
        ;

        companion object {
            fun fromChar(c: Char): Trace? = entries.firstOrNull { it.char == c }

            fun fromBits(n: Int): Trace? = entries.firstOrNull { it.bits == n }
        }
    }

    fun match(
        dir: Direction,
        char: Char,
    ): Boolean? =
        when (char) {
            '#' -> false
            '.' -> null
            else -> Trace.fromChar(char)!!.bits and dir.opposite.bit != 0
        }

    fun fixable(
        i: Int,
        j: Int,
        grid: Array<CharArray>,
    ): Char? {
        if (grid[i][j] != '.') {
            return null
        }
        var must = 0
        var can = ALL_DIRECTIONS
        for (dir in Direction.entries) {
            val (di, dj) = dir.vector
            val matches = match(dir, grid[i + di][j + dj])
            when (matches) {
                true -> {
                    must = must or dir.bit
                }

                false -> {
                    can = can and dir.bit.inv()
                }

                null -> {}
            }
        }
        return Trace.fromBits(must)?.char
            ?: Trace.fromBits(can)?.char
    }

    fun fixIfPossible(
        i: Int,
        j: Int,
        grid: Array<CharArray>,
    ) {
        val char = fixable(i, j, grid) ?: return
        grid[i][j] = char
        for (direction in Direction.entries) {
            val (di, dj) = direction.vector
            fixIfPossible(i + di, j + dj, grid)
        }
    }

    override fun part1(input: List<String>): String {
        val N = input.size
        val M = input[0].length

        val grid =
            Array(N + 2) { i ->
                CharArray(M + 2) { j ->
                    if (i == 0 || i == N + 1 || j == 0 || j == M + 1) {
                        '#'
                    } else {
                        input[i - 1][j - 1]
                    }
                }
            }

        for (i in 1..N) {
            for (j in 1..M) {
                fixIfPossible(i, j, grid)
            }
        }

        var totalCost = 0L
        for (i in 0 until N) {
            for (j in 0 until M) {
                Trace.fromChar(grid[i + 1][j + 1])?.let {
                    totalCost += it.cost * (1 + i + j * 1000)
                }
            }
        }

        return totalCost.toString()
    }

    override fun part2(input: List<String>): String = "Unimplemented"
}
