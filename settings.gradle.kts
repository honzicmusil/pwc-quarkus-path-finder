pluginManagement {
    val quarkusPluginVersion: String = "3.31.2"
    val quarkusPluginId: String = "io.quarkus"
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id(quarkusPluginId) version quarkusPluginVersion
    }
}

rootProject.name = "pwc-quarkus-path-finder"

include(
    "model",
    "db",
    "service",
    "rest-client",
    "rest-server",
    "application",
    "report"
)
