package aoc

import kotlin.math.abs

object Day03 : Day {
    override val number = 3

    override fun part1(input: List<String>): String {

        val N = input.size
        val M = input[0].length

        var nSquares = 0
        for ((i, line) in input.withIndex()) {
            for ((j, point) in line.withIndex()) {
                if (point == '#') {
                    for (n in 1 until minOf(N - i, M-j)) {
                        if (input[i][j+n] == '#' && input[i+n][j] == '#' && input[i+n][j+n] == '#') {
                            nSquares++
                        }
                    }
                }
            }
        }
        return nSquares.toString()
    }


    override fun part2(input: List<String>): String {

        val N = input.size
        val M = input[0].length

        var nAlignedSquares = part1(input).toInt()

        var nRotatedSquares = 0

        for ((x1, line) in input.withIndex()) {
            for ((y1, point) in line.withIndex()) {
                if (point == '#') {
                    for (x2 in x1 + 1 until N) {
                        for (y2 in y1 + 1 until M) {
                            if (input[x2][y2] == '#') {
                                val dx = x2-x1
                                val dy = y2-y1
                                val x3 = x2 + dy
                                val y3 = y2 - dx
                                val x4 = x1 + dy
                                val y4 = y1 - dx
                                if (x3 < N && y4 >= 0 && input[x3][y3] == '#' && input[x4][y4] == '#') {
                                    nRotatedSquares++
                                }
                            }
                        }
                    }
                }
            }
        }

        return (nAlignedSquares + nRotatedSquares).toString()
    }
}
