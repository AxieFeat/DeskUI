/**
 * Base Gradle convention plugin for modules.
 */

plugins {
    id("java-library")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(
            rootProject.findProperty("javaVersion").toString().toIntOrNull()
                ?: throw IllegalStateException("Java version not specified")
        ))
    }
}

tasks.test {
    useJUnitPlatform()
}


