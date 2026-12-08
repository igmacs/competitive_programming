package aoc

import kotlin.math.abs
import kotlin.math.round

object Day07 : Day {
    override val number = 7

    data class Point( // used both for points and vectors
        val x: Double,
        val y: Double,
    ) {
        constructor(x: Int, y: Int) : this(x.toDouble(), y.toDouble())

        operator fun plus(other: Point) = Point(x + other.x, y + other.y)

        operator fun minus(other: Point) = Point(x - other.x, y - other.y)

        operator fun unaryMinus() = Point(-x, -y)

        operator fun div(factor: Int) = Point(x / factor, y / factor)

        operator fun div(factor: Double) = Point(x / factor, y / factor)

        operator fun times(factor: Double) = Point(x * factor, y * factor)
    }

    sealed interface Instruction {
        fun follow(): Point?

        fun toEquation(target: Location): Equation?
    }

    data class At(
        val coordinates: Point,
    ) : Instruction {
        override fun follow(): Point? = coordinates

        override fun toEquation(target: Location): Equation =
            Equation(
                coefficients = mapOf(target.id to 1.0),
                constant = coordinates,
            )
    }

    data class From(
        val reference: Location,
        val vector: Point,
    ) : Instruction {
        override fun follow(): Point? = reference.locate()?.plus(vector)

        override fun toEquation(target: Location): Equation =
            Equation(
                coefficients =
                    mapOf(
                        target.id to 1.0,
                        reference.id to -1.0,
                    ),
                constant = vector,
            )
    }

    data class Between(
        val locationA: Location,
        val locationB: Location,
    ) : Instruction {
        override fun follow(): Point? {
            val pointA = locationA.locate() ?: return null
            val pointB = locationB.locate() ?: return null
            return (pointA + pointB) / 2
        }

        override fun toEquation(target: Location): Equation =
            Equation(
                coefficients =
                    mapOf(
                        locationA.id to 1.0,
                        locationB.id to 1.0,
                        target.id to -2.0,
                    ),
                constant = Point(0.0, 0.0),
            )
    }

    data class OpposedTo(
        val center: Location,
        val other: Location,
    ) : Instruction {
        override fun follow(): Point? {
            val middle = center.locate() ?: return null
            val opposed = other.locate() ?: return null
            return middle + (middle - opposed)
        }

        override fun toEquation(target: Location): Equation? = null // This instruction always come from a between
        // instruction so it would be duplicated
    }

    class Location(
        val id: String,
    ) {
        private var coordinates: Point? = null
        private val instructions: MutableList<Instruction> = mutableListOf()
        private var locating: Boolean = false

        override fun toString(): String = id

        fun addInstruction(instruction: Instruction) {
            instructions += instruction
        }

        fun setCoordinates(coordinates: Point) {
            this.coordinates = coordinates
        }

        fun locate(): Point? {
            if (coordinates != null) {
                return coordinates
            }
            if (locating) {
                return null
            }
            locating = true
            for (i in instructions) {
                val loc = i.follow()
                if (loc != null) {
                    coordinates = loc
                    locating = false
                    return loc
                }
            }
            return null
        }

        fun toEquations(): List<Equation> {
            val equations =
                instructions
                    .mapNotNull { it.toEquation(this) }

            val point = coordinates ?: return equations

            return equations +
                Equation(
                    coefficients = mapOf(id to 1.0),
                    constant = point,
                )
        }
    }

    override fun part1(input: List<String>): String {
        val locations = parseLocations(input)
        return locations["SHOVEL"]?.locate()?.toString() ?: "Shovel not found"
    }

    private fun parseLocations(input: List<String>): Map<String, Location> {

        val atRegex = Regex("at (-?\\d+),(-?\\d+)")
        val fromRegex = Regex("([+-]?\\d+),([+-]?\\d+) from (\\w+)")
        val betweenRegex = Regex("between (\\w+) and (\\w+)")

        val locations: MutableMap<String, Location> = mutableMapOf()

        fun getLocation(id: String): Location = locations.getOrPut(id) { Location(id) }

        for (line in input) {
            val (id, isWhere) = line.split(" is ")

            val atMatch = atRegex.matchEntire(isWhere)
            if (atMatch != null) {
                val (x, y) = atMatch.destructured
                getLocation(id).addInstruction(At(Point(x.toInt(), y.toInt())))
                continue
            }

            val fromMatch = fromRegex.matchEntire(isWhere)
            if (fromMatch != null) {
                val (dx, dy, otherId) = fromMatch.destructured
                val vector = Point(dx.toInt(), dy.toInt())
                val location = getLocation(id)
                val otherLocation = getLocation(otherId)
                location.addInstruction(From(otherLocation, vector))
                otherLocation.addInstruction(From(location, -vector))
                continue
            }

            val betweenMatch = betweenRegex.matchEntire(isWhere)
            if (betweenMatch != null) {
                val (idA, idB) = betweenMatch.destructured
                val location = getLocation(id)
                val locationA = getLocation(idA)
                val locationB = getLocation(idB)
                location.addInstruction(Between(locationA, locationB))
                locationA.addInstruction(OpposedTo(location, locationB))
                locationB.addInstruction(OpposedTo(location, locationA))
                continue
            }
        }

        return locations
    }

    override fun part2(input: List<String>): String {
        val locations = parseLocations(input)

        val equations =
            locations
                .values
                .flatMap { it.toEquations() }

        val solution = solveLinearEquations(equations)

        solution.entries.forEach { (id, v) -> locations[id]?.setCoordinates(v) }

        return locations["X"]
            ?.locate()
            ?.let { (x, y) -> Pair(round(x).toInt(), round(y).toInt()) }
            ?.toString() ?: "X not found"
    }

    class Equation(
        coefficients: Map<String, Double>,
        constant: Point,
    ) {
        private val coefficients = coefficients.toMutableMap()

        var constant: Point = constant
            private set

        private fun isZero(value: Double): Boolean = abs(value) < 0.001

        fun firstNonZeroCoefficient(): String? =
            coefficients.entries
                .firstOrNull { (_, coefficient) -> !isZero(coefficient) }
                ?.key

        fun reduce(
            variable: String,
            pivot: Equation,
        ) {
            if (!coefficients.containsKey(variable)) {
                return
            }

            val pivotCoefficient = pivot.coefficients.getValue(variable)
            val factor = coefficients.getValue(variable) / pivotCoefficient

            pivot.coefficients.forEach { (id, coefficient) ->
                coefficients[id] =
                    coefficients.getOrDefault(id, 0.0) - factor * coefficient
            }
            constant -= pivot.constant * factor
        }

        fun getSolution(): Pair<String, Point>? {
            val (id, coefficient) =
                coefficients.entries
                    .filter { (_, value) -> !isZero(value) }
                    .singleOrNull()
                    ?: return null

            return id to constant / coefficient
        }
    }

    private fun solveLinearEquations(equations: List<Equation>): Map<String, Point> {
        for (equation in equations) {
            val variable = equation.firstNonZeroCoefficient() ?: continue

            for (eq in equations) {
                if (eq !== equation) {
                    eq.reduce(variable, equation)
                }
            }
        }

        return equations
            .mapNotNull { it.getSolution() }
            .associate { (id, coordinates) -> id to coordinates }
    }
}
