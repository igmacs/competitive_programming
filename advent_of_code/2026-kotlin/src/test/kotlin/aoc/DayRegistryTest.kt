package aoc

import kotlin.test.Test
import kotlin.test.assertEquals

class DayRegistryTest {
    @Test
    fun `all Advent of Code days are registered`() {
        for (day in 1..25) {
            assertEquals(day, DayRegistry.get(day).number)
        }
    }
}
