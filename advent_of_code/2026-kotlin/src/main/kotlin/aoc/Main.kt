package aoc

private data class Options(
    val day: Int,
    val part: Int?,
    val sample: Boolean,
    val year: Int,
    val inputPath: String?,
)

fun main(args: Array<String>) {
    if (args.isEmpty() || args.any { it == "--help" || it == "-h" }) {
        printUsage()
        return
    }

    val options = parseOptions(args)
    val day = DayRegistry.get(options.day)
    val input = InputLoader.load(options.year, options.day, options.sample, options.inputPath)
    val parts = options.part?.let(::listOf) ?: listOf(1, 2)

    println("Year ${options.year}, day ${"%02d".format(options.day)}${if (options.sample) " (sample)" else ""}")
    for (part in parts) {
        val answer = when (part) {
            1 -> day.part1(input)
            2 -> day.part2(input)
            else -> error("Part must be 1 or 2, but was $part.")
        }
        println("Part $part: $answer")
    }
}

private fun parseOptions(args: Array<String>): Options {
    val day = args.firstOrNull { !it.startsWith("-") }?.toIntOrNull()
        ?: error("Missing day. Run with --help for usage.")
    var part: Int? = null
    var sample = false
    var year = 2026
    var inputPath: String? = null
    var index = 0

    while (index < args.size) {
        val arg = args[index]
        when (arg) {
            day.toString() -> Unit
            "--sample" -> sample = true
            "--part" -> part = args.valueAfter(index, arg).toIntOrNull()
            "--year" -> year = args.valueAfter(index, arg).toIntOrNull()
                ?: error("Year must be a number.")
            "--input" -> inputPath = args.valueAfter(index, arg)
            else -> if (arg.startsWith("-")) error("Unknown option: $arg")
        }
        index += if (arg == "--part" || arg == "--year" || arg == "--input") 2 else 1
    }

    return Options(day, part, sample, year, inputPath)
}

private fun Array<String>.valueAfter(index: Int, option: String): String = getOrNull(index + 1)
    ?: error("$option requires a value.")

private fun printUsage() {
    println(
        """
        Usage:
          ./gradlew run --args="<day> [options]"
          ./gradlew day01 [-Psample=true] [-Ppart=1]

        Options:
          --sample          Use dayXX.sample.txt instead of dayXX.txt
          --part 1|2        Run only one part
          --year <year>     Choose a year's input directory (default: 2026)
          --input <path>    Read input from a file outside resources

        Examples:
          ./gradlew run --args="1 --sample"
          ./gradlew run --args="7 --part 2"
          ./gradlew day03 -Psample=true
        """.trimIndent()
    )
}
