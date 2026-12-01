plugins {
    kotlin("jvm") version "2.2.21"
}

group = "autonova"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    // kotlin.test + JUnit 5 (équivalent de xUnit)
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.SHORT
    }
}
