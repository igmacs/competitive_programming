package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readLines

object InputLoader {
    fun load(year: Int, day: Int, sample: Boolean, inputPath: String? = null): List<String> {
        if (inputPath != null) {
            val path = Path.of(inputPath)
            check(Files.exists(path)) { "Input file does not exist: $path" }
            return path.readLines()
        }

        val suffix = if (sample) ".sample" else ""
        val resource = "$year/day%02d$suffix.txt".format(day)
        val stream = InputLoader::class.java.classLoader.getResourceAsStream(resource)
            ?: error(
                "Input not found: src/main/resources/$resource\n" +
                    "Create that file, or pass --input <path>."
            )

        return stream.bufferedReader().use { it.readLines() }
    }
}
