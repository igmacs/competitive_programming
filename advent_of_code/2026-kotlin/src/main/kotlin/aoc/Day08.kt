package aoc

import kotlin.math.floor
import kotlin.math.sqrt

object Day08 : Day {
    override val number = 8

    override fun part1(input: List<String>): String {
        // Looks like it can be optimized, but input doesn't look long
        // enough to not be able to be brute forced

        val seed = input[0].split(" ")[1]
        val start = input[1].split(" ")[2].toInt()
        val length = input[2].split(" ")[2].toInt()

        val password = StringBuilder(seed)

        var step = 1
        while (password.length < start + length) {
            password.append(
                password
                    .substring(step - 1, step - 1 + step)
                    .reversed(),
            )
            step++
        }

        return password.substring(start - 1, start - 1 + length)
    }

    private const val PART_TWO_OFFSET = 100_000_000_000_000L

    private fun triangularNumber(n: Long): Long = n * (n + 1) / 2

    override fun part2(input: List<String>): String {
        val seed = input[0].split(" ")[1]
        val start = input[1].split(" ")[2].toLong() + PART_TWO_OFFSET
        val length = input[2].split(" ")[2].toInt()

        val requiredAddedLength = start - 1 + length - seed.length

        // total length added to the seed at step N: N(N+1)/2
        var nSteps = floor(sqrt((requiredAddedLength) * 2.0)).toLong()
        if (triangularNumber(nSteps) < requiredAddedLength) {
            // Simpler than solving the quadratic equation
            nSteps += 1
        }

        return buildString(length) {
            for (i in 0 until length) {
                var previousLength = seed.length + triangularNumber(nSteps - 1)
                var pos = start + i
                for (j in nSteps downTo 1) {
                    if (pos > previousLength) {
                        pos = j + j - (pos - previousLength)
                    }

                    previousLength -= j - 1
                }
                this.append(seed[(pos - 1).toInt()])
            }
        }
    }
}
