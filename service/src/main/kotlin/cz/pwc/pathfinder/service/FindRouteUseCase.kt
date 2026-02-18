package cz.pwc.pathfinder.service

/**
 * Use case interface for finding the shortest land route between two countries.
 */
interface FindRouteUseCase {
    fun findRoute(
        origin: String,
        destination: String,
    ): List<String>
}
