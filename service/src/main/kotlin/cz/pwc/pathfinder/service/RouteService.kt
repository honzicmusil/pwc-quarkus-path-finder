package cz.pwc.pathfinder.service

import cz.pwc.pathfinder.db.repository.CountryRepository
import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import io.quarkus.logging.Log
import io.quarkus.runtime.StartupEvent
import jakarta.annotation.Priority
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes
import java.util.Collections
import java.util.LinkedList
import java.util.TreeSet

/**
 * BFS-based route-finding service. Loads all countries from the database at startup
 * into a sorted in-memory adjacency map, then answers route queries with zero DB access.
 *
 * Neighbours are iterated in alphabetical order (via [TreeSet]) to guarantee
 * deterministic shortest paths across JVM restarts.
 */
@ApplicationScoped
class RouteService(
    private val countryRepository: CountryRepository,
) : FindRouteUseCase {
    private var adjacency: Map<String, Set<String>> = emptyMap()

    @Suppress("UnusedParameter")
    fun onStartup(
        @Observes @Priority(20) event: StartupEvent,
    ) {
        initAdjacencyMap()
    }

    internal fun initAdjacencyMap() {
        Log.info("Building in-memory adjacency map from database...")
        val countries = countryRepository.findAllCountries()
        val map = mutableMapOf<String, Set<String>>()
        for (country in countries) {
            map[country.cca3] = Collections.unmodifiableSortedSet(TreeSet(country.borders))
        }
        adjacency = Collections.unmodifiableMap(map)

        val withBorders = adjacency.values.count { it.isNotEmpty() }
        val islands = adjacency.size - withBorders
        Log.infof(
            "Adjacency map ready: %d countries (%d with land borders, %d islands)",
            adjacency.size,
            withBorders,
            islands,
        )
    }

    override fun findRoute(
        origin: String,
        destination: String,
    ): List<String> {
        Log.debugf("Route request: %s -> %s", origin, destination)

        if (origin == destination) {
            return listOf(origin)
        }
        if (origin !in adjacency) {
            throw RouteNotFoundException("Country code '$origin' not found")
        }
        if (destination !in adjacency) {
            throw RouteNotFoundException("Country code '$destination' not found")
        }
        return bfs(origin, destination)
    }

    private fun bfs(
        origin: String,
        destination: String,
    ): List<String> {
        val queue: java.util.Queue<String> = LinkedList()
        val parentMap = mutableMapOf<String, String>()
        val visited = mutableSetOf<String>()

        queue.add(origin)
        visited.add(origin)

        while (queue.isNotEmpty()) {
            val current = queue.poll()
            if (current == destination) {
                return reconstructPath(parentMap, origin, destination)
            }
            for (neighbor in adjacency.getOrDefault(current, emptySet())) {
                if (neighbor !in visited) {
                    visited.add(neighbor)
                    parentMap[neighbor] = current
                    queue.add(neighbor)
                }
            }
        }
        throw RouteNotFoundException("No land route found from $origin to $destination")
    }

    private fun reconstructPath(
        parentMap: Map<String, String>,
        origin: String,
        destination: String,
    ): List<String> {
        val path = mutableListOf<String>()
        var current = destination
        while (current != origin) {
            path.add(current)
            current = parentMap[current]!!
        }
        path.add(origin)
        path.reverse()
        return path
    }
}
