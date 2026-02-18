plugins {
    java
    base
    jacoco
}

val sourceModules = listOf("model", "db", "service", "rest-client", "rest-server", "application")

val jacocoAggregateReport by tasks.registering(JacocoReport::class) {
    dependsOn(sourceModules.map { ":$it:test" })

    additionalSourceDirs.setFrom(sourceModules.map { project(":$it").file("src/main/kotlin") })
    additionalClassDirs.setFrom(
        sourceModules.map {
            project(":$it").layout.buildDirectory.dir("classes/kotlin/main")
        }
    )
    executionData.setFrom(
        sourceModules.map {
            project(":$it").layout.buildDirectory.file("jacoco/test.exec")
        }
    )

    reports {
        html.required.set(true)
        csv.required.set(true)
    }
}
