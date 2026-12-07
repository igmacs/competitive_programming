package aoc

object Day07 : Day {
    override val number = 7

    data class Point( // used both for points and vectors
        val x: Int,
        val y: Int,
    ) {
        operator fun plus(other: Point) = Point(x + other.x, y + other.y)

        operator fun minus(other: Point) = Point(x - other.x, y - other.y)

        operator fun unaryMinus() = Point(-x, -y)

        operator fun div(factor: Int) = Point(x / factor, y / factor)
    }

    sealed interface Instruction {
        fun follow(): Point?
    }

    data class At(
        val coordinates: Point,
    ) : Instruction {
        override fun follow(): Point? = coordinates
    }

    data class From(
        val reference: Location,
        val vector: Point,
    ) : Instruction {
        override fun follow(): Point? = reference.locate()?.plus(vector)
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
    }

    override fun part1(input: List<String>): String {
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

        return locations["SHOVEL"]?.locate()?.toString() ?: "Shovel not found"
    }

    override fun part2(input: List<String>): String = "Unimplemented"
}
