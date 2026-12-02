# Advent of Code in Kotlin

A small Kotlin/Gradle setup for solving Advent of Code one day at a time.

## Prerequisites

The Gradle wrapper downloads the required Gradle distribution. A JDK 21 installation is required.

## Add a puzzle

1. Put your personal input in `src/main/resources/2026/day01.txt`.
2. Put the example input in `src/main/resources/2026/day01.sample.txt`.
3. Implement `Day01` in `src/main/kotlin/aoc/Day01.kt`.

Repeat the same pattern for another day. Each day is registered in `DayRegistry` already, so no additional wiring is needed.

Puzzle inputs are ignored by Git. Sample inputs remain trackable.

## Run a solution

```bash
# Run both parts with the personal input
./gradlew run --args="1"

# Run the sample input
./gradlew run --args="1 --sample"

# Run only part 2
./gradlew run --args="1 --part 2"

# Use a direct input file
./gradlew run --args="1 --input /path/to/input.txt"
```

There are also shortcuts for each day:

```bash
./gradlew day01
./gradlew day01 -Psample=true
./gradlew day01 -Ppart=2
```

Run `./gradlew tasks --group="advent of code"` to list all day shortcuts.

## Project layout

```text
src/main/kotlin/aoc/       Solution code and runner
src/main/resources/2026/  Puzzle and sample inputs
src/test/kotlin/aoc/       Tests
```

The starter files currently throw a clear error until you implement each puzzle.
