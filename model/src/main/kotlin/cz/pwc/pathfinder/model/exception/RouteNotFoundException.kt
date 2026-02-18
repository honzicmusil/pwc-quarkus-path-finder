package cz.pwc.pathfinder.model.exception

/**
 * Thrown when no land route can be found between two countries
 * or when a requested country code does not exist.
 */
class RouteNotFoundException(message: String) : RuntimeException(message)
