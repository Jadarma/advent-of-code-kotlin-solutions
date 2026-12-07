import org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
import org.gradle.api.tasks.testing.logging.TestLogEvent.*

plugins {
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
}

kotlin {
    jvmToolchain(25)
}

sourceSets {
    main.configure {
        kotlin.srcDir("$projectDir/solutions")
    }
    test.configure {
        kotlin.srcDir("$projectDir/tests")
        resources.srcDir("$projectDir/inputs")
    }
}

repositories {
    mavenCentral()
}

dependencies {
    val aocktVersion = "0.4.1"
    val kotestVersion = "6.2.7"
    val kotlinSerializationVersion = "1.13.0"

    implementation("io.github.jadarma.aockt:aockt-core:$aocktVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinSerializationVersion")
    testImplementation("io.github.jadarma.aockt:aockt-test:$aocktVersion")
    testImplementation("io.kotest:kotest-runner-junit5:$kotestVersion")

    // For those pesky Linear Algebra days... Am sorry.
    // Current list of shame: Y2025D10, Y2026D07
    implementation("tools.aqua:z3-turnkey:5.3.3")
}

tasks.test {
    useJUnitPlatform()

    // Don't cache tests, make them run again every time.
    outputs.upToDateWhen { false }

    // Pass along system properties for Kotest.
    systemProperties = System.getProperties()
        .asIterable()
        .filter { it.key.toString().startsWith("kotest.") }
        .associate { it.key.toString() to it.value }

    // Configure Kotest. The FQN is required for locating the custom test config.
    systemProperty("kotest.framework.config.fqn", "aockt.TestConfig")

    // Display nicer test logs when running from CLI.
    testLogging {
        events = setOf(PASSED, FAILED, SKIPPED)
        exceptionFormat = FULL
        showStandardStreams = true
        showCauses = true
        showExceptions = true
        showStackTraces = false

        // Prints a summary at the end.
        addTestListener(object : TestListener {
            override fun beforeTest(testDescriptor: TestDescriptor) = Unit
            override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) = Unit
            override fun beforeSuite(suite: TestDescriptor) = Unit
            override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                if (suite.parent != null) return
                with(result) {
                    println(
                        "\nResults: $resultType (" +
                                "$testCount tests, " +
                                "$successfulTestCount passed, " +
                                "$failedTestCount failed, " +
                                "$skippedTestCount skipped" +
                                ")"
                    )
                }
            }
        })
    }
}
