package cz.pwc.pathfinder.restserver.dto

/**
 * Response DTO containing the ordered list of country codes forming a land route.
 *
 * @property route Immutable sequence of ISO 3166-1 alpha-3 codes from origin to destination.
 */
data class RouteResponse(val route: List<String>)
