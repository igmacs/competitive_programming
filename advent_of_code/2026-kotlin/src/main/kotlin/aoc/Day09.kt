package aoc

private typealias TraceRule =
    (Day09.Cell, Day09.Grid, Day09.Trace, Day09.Direction) -> Boolean

object Day09 : Day {
    override val number = 9

    enum class Direction(
        val bit: Int,
        val di: Int,
        val dj: Int,
    ) {
        UP(1, -1, 0),
        DOWN(2, 1, 0),
        LEFT(4, 0, -1),
        RIGHT(8, 0, 1),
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
        }
    }

    class Cell(
        val i: Int,
        val j: Int,
        var char: Char,
    ) {
        var furthest: Cell = this
    }

    class Grid(
        input: List<String>,
    ) : Iterable<Cell> {
        private val height = input.size
        private val width = input[0].length
        private val cells =
            Array(height + 2) { i ->
                Array(width + 2) { j ->
                    Cell(
                        i,
                        j,
                        if (i == 0 || i == height + 1 || j == 0 || j == width + 1) {
                            '#'
                        } else {
                            input[i - 1][j - 1]
                        },
                    )
                }
            }

        var pendingTraces = cells.sumOf { row -> row.count { it.char == '.' } }
            private set

        val isComplete: Boolean
            get() = pendingTraces == 0

        init {
            for (cell in this) {
                connectedNeighbors(cell)
                    .filter { neighbor ->
                        neighbor.i > cell.i || (neighbor.i == cell.i && neighbor.j > cell.j)
                    }.forEach { neighbor ->
                        connectChains(cell, neighbor)
                    }
            }
        }

        operator fun get(
            i: Int,
            j: Int,
        ): Cell = cells[i][j]

        operator fun get(
            point: Cell,
            direction: Direction,
        ): Cell = cells[point.i + direction.di][point.j + direction.dj]

        fun fixTrace(
            cell: Cell,
            trace: Trace,
        ): Map<Cell, Cell> {
            cell.char = trace.char
            pendingTraces--
            val originalFurthest =
                (this.pointedNeighbors(cell, trace) + cell)
                    .map { it.furthest }
                    .associate { it to it.furthest }

            connectedNeighbors(cell).forEach { neighbor ->
                connectChains(cell, neighbor)
            }
            return originalFurthest
        }

        fun backtrackFix(
            cell: Cell,
            char: Char,
            originalFurthest: Map<Cell, Cell>,
        ) {
            pendingTraces++
            cell.char = char
            originalFurthest.entries.forEach { (point, furthest) -> point.furthest = furthest }
        }

        override fun iterator(): Iterator<Cell> =
            object : Iterator<Cell> {
                private var i = 1
                private var j = 1

                override fun hasNext(): Boolean = i <= height

                override fun next(): Cell {
                    if (!hasNext()) {
                        throw NoSuchElementException()
                    }

                    val cell = cells[i][j]
                    if (j == width) {
                        i++
                        j = 1
                    } else {
                        j++
                    }
                    return cell
                }
            }

        private fun connectChains(
            first: Cell,
            second: Cell,
        ) {
            val aux = first.furthest
            first.furthest.furthest = second.furthest
            second.furthest.furthest = aux
        }

        internal fun pointedNeighbors(
            cell: Cell,
            trace: Trace? = Trace.fromChar(cell.char),
        ): List<Cell> {
            trace ?: return emptyList()
            return Direction.entries
                .filter { direction -> trace.bits and direction.bit != 0 }
                .map { direction -> this[cell, direction] }
        }

        internal fun connectedNeighbors(
            cell: Cell,
            trace: Trace? = Trace.fromChar(cell.char),
        ): List<Cell> = pointedNeighbors(cell, trace).filter { neighbor -> Trace.fromChar(neighbor.char) != null }
    }

    private val PART1_RULES: List<TraceRule> =
        listOf(
            { cell, grid, trace, direction ->
                val neighbor = grid[cell, direction]
                trace.bits and direction.bit == 0 || neighbor.char != '#'
            },
            { cell, grid, trace, direction ->
                val neighbor = grid[cell, direction]
                neighbor.char == '.' ||
                    (neighbor in grid.pointedNeighbors(cell, trace)) ==
                    (cell in grid.pointedNeighbors(neighbor))
            },
        )

    private val PART2_RULES: List<TraceRule> =
        PART1_RULES + { cell, grid, candidate, _ ->
            val neighbors = grid.connectedNeighbors(cell, candidate)
            neighbors.size < 2 ||
                neighbors[0].furthest !== neighbors[1] ||
                grid.pendingTraces == 1
        }

    fun fixable(
        cell: Cell,
        grid: Grid,
        maxDepth: Int,
        rules: List<TraceRule>,
    ): List<Trace> {
        if (cell.char != '.') {
            return emptyList()
        }

        val possible =
            if (maxDepth == 1) {
                Trace.entries.filter { trace ->
                    Direction.entries.all { direction ->
                        rules.all { rule ->
                            rule(cell, grid, trace, direction)
                        }
                    }
                }
            } else {
                fixable(cell, grid, maxDepth - 1, rules)
            }
        if (maxDepth == 1 || possible.size <= 1) {
            return possible
        }

        return possible.filter { candidate ->
            val originalChar = cell.char
            val originalFurthest = grid.fixTrace(cell, candidate)
            try {
                Direction.entries
                    .filter { direction ->
                        grid[cell, direction].char == '.'
                    }.all { direction ->
                        val neighbor = grid[cell, direction]
                        fixable(neighbor, grid, maxDepth - 1, rules).isNotEmpty()
                    }
            } finally {
                grid.backtrackFix(cell, originalChar, originalFurthest)
            }
        }
    }

    fun fixIfPossible(
        cell: Cell,
        grid: Grid,
        maxDepth: Int,
        rules: List<TraceRule>,
    ) {
        val trace = fixable(cell, grid, maxDepth, rules).singleOrNull() ?: return
        grid.fixTrace(cell, trace)
        for (direction in Direction.entries) {
            val neighbor = grid[cell, direction]
            fixIfPossible(neighbor, grid, maxOf(1, maxDepth - 1), rules)
        }
    }

    private fun computeCost(grid: Grid): Long {
        var totalCost = 0L
        for (cell in grid) {
            Trace.fromChar(cell.char)?.let {
                totalCost += it.cost * (1 + (cell.i - 1) + (cell.j - 1) * 1000)
            }
        }
        return totalCost
    }

    override fun part1(input: List<String>): String {
        val grid = Grid(input)

        for (cell in grid) {
            fixIfPossible(cell, grid, maxDepth = 1, rules = PART1_RULES)
        }

        return computeCost(grid).toString()
    }

    override fun part2(input: List<String>): String {
        val grid = Grid(input)

        val MAX_DEPTH = 10 // For debugging purposes, 4 is enough for my input

        for (maxDepth in 1..MAX_DEPTH) {
            for (cell in grid) {
                fixIfPossible(cell, grid, maxDepth, PART2_RULES)
            }

            if (grid.isComplete) {
                break
            }
        }

        return computeCost(grid).toString()
    }
}
