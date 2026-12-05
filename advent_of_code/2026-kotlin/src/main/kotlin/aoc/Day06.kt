package aoc

import kotlin.math.sqrt

object Day06 : Day {
    override val number = 6

    override fun part1(input: List<String>): String {
        val allIds = input.flatMap { it.split("-", ",") }.map { it.toInt() }.toSet()

        val squareLength = sqrt(allIds.size.toDouble()).toInt()

        // The example has incremental ids, but we can't assume that, so no list
        val adjacencyMap = allIds.associate { it to mutableListOf<Int>() }

        for (line in input) {
            val (id, ids) = line.split("-")
            val id1 = id.toInt()
            for (id2 in ids.split(",").map { n -> n.toInt() }) {
                adjacencyMap[id1]?.add(id2)
                adjacencyMap[id2]?.add(id1)
            }
        }

        var (nextInDiagonal, flanks) = adjacencyMap.entries.first { (k, v) -> v.size == 2 }
        var (x, y) = flanks
        repeat(squareLength / 2) {
            nextInDiagonal =
                adjacencyMap
                    .getValue(x)
                    .intersect(adjacencyMap.getValue(y))
                    .filterNot { it == nextInDiagonal }
                    .first()
            val (newX, newY) = (adjacencyMap.getValue(nextInDiagonal).filterNot { it == x || it == y })
            x = newX
            y = newY
        }

        return nextInDiagonal.toString()
    }

    data class Point(
        val x: Int,
        val y: Int,
    ) {
        operator fun plus(other: Point) = Point(x + other.x, y + other.y)

        operator fun minus(other: Point) = Point(x - other.x, y - other.y)
    }

    override fun part2(input: List<String>): String {
        val allIds = input.flatMap { it.split("-", ",") }.map { it.toInt() }.toSet()

        val squareLength = sqrt(allIds.size.toDouble()).toInt()

        // The example has incremental ids, but we can't assume that, so no list
        val adjacencyMap = allIds.associate { it to mutableListOf<Int>() }

        val location = mutableMapOf<Int, Point>()

        for (line in input) {
            val (id, ids) = line.split("-")
            val id1 = id.toInt()
            for (id2 in ids.split(",").map { n -> n.toInt() }) {
                adjacencyMap[id1]?.add(id2)
                adjacencyMap[id2]?.add(id1)
            }
        }

        val grid = Array(squareLength) { Array<Int>(squareLength) { 0 } }
        // val location = allIds.associate{it to Pair(-1,-1)}

        val (corner, neighbours) = adjacencyMap.entries.first { (k, v) -> v.size == 2 }

        grid[0][0] = corner
        location[corner] = Point(0, 0)
        grid[0][1] = neighbours[0]
        location[neighbours[0]] = Point(0, 1)
        grid[1][0] = neighbours[1]
        location[neighbours[1]] = Point(1, 0)

        // First column
        for (i in 2 until squareLength) {
            val id =
                adjacencyMap
                    .getValue(grid[i - 1][0])
                    .filter { adjacencyMap.getValue(it).size < 4 }
                    .filter { it != grid[i - 2][0] }
                    .first()
            grid[i][0] = id
            location[id] = Point(i, 0)
        }

        // First row
        for (j in 2 until squareLength) {
            val id =
                adjacencyMap
                    .getValue(grid[0][j - 1])
                    .filter { adjacencyMap.getValue(it).size < 4 }
                    .filter { it != grid[0][j - 2] }
                    .first()
            grid[0][j] = id
            location[id] = Point(0, j)
        }

        // Rest of the grid
        for (i in 1 until squareLength) {
            for (j in 1 until squareLength) {
                val id =
                    adjacencyMap
                        .getValue(grid[i - 1][j])
                        .intersect(adjacencyMap.getValue(grid[i][j - 1]))
                        .filterNot { it == grid[i - 1][j - 1] }
                        .first()
                grid[i][j] = id
                location[id] = Point(i, j)
            }
        }

        // val after = listOf(Point(11,20), Point(10,22), Point(12,20))
        val after = listOf(Point(47, 30), Point(29, 59), Point(56, 35))

        val before = listOf(1, 2, 3).map { location.getValue(it) }

        val transformations = before.zip(after)

        // Don't remember my algebra but number of possible
        // transformations is small
        val isometries: List<(Point) -> Point> =
            listOf(
                { (x, y) -> Point(x, y) },
                { (x, y) -> Point(-x, y) },
                { (x, y) -> Point(x, -y) },
                { (x, y) -> Point(-x, -y) },
                { (x, y) -> Point(y, x) },
                { (x, y) -> Point(-y, x) },
                { (x, y) -> Point(y, -x) },
                { (x, y) -> Point(-y, -x) },
            )

        val orientation =
            isometries
                .filter { isometry ->
                    1 ==
                        transformations
                            .map { (before, after) ->
                                after - isometry(before)
                            }.toSet()
                            .size
                }.first()

        val translation = after[0] - orientation(before[0])

        // val target = 7
        val target = 2026

        return (orientation(location.getValue(target)) + translation).toString()
    }
}
