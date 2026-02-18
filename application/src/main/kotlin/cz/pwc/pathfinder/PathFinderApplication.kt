package cz.pwc.pathfinder

import io.quarkus.runtime.Quarkus
import io.quarkus.runtime.annotations.QuarkusMain

/**
 * Quarkus application entry point for the PathFinder service.
 * All module wiring is handled by CDI bean discovery across the multi-module project.
 */
@QuarkusMain
object PathFinderApplication {
    @JvmStatic
    fun main(args: Array<String>) {
        @Suppress("SpreadOperator")
        Quarkus.run(*args)
    }
}
