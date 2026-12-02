import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.JavaExec

plugins {
    kotlin("jvm") version "2.1.20"
    application
}

group = "aoc"
version = "1.0-SNAPSHOT"

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("aoc.MainKt")
}

tasks.test {
    useJUnitPlatform()
}

// Creates ./gradlew day01, ./gradlew day02, ... shortcuts.
// Add -Psample=true or -Ppart=2 when using one of these tasks.
val sample = providers.gradleProperty("sample").map(String::toBoolean).orElse(false)
val part = providers.gradleProperty("part")

(1..25).forEach { day ->
    tasks.register<JavaExec>("day%02d".format(day)) {
        group = "advent of code"
        description = "Run Advent of Code day $day"
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass.set(application.mainClass)
        args(day.toString())
        if (sample.get()) args("--sample")
        part.orNull?.let { args("--part", it) }
    }
}
