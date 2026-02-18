package cz.pwc.pathfinder.restserver.controller

import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import cz.pwc.pathfinder.restserver.dto.RouteResponse
import cz.pwc.pathfinder.service.FindRouteUseCase
import io.quarkus.logging.Log
import io.smallrye.faulttolerance.api.RateLimit
import io.smallrye.faulttolerance.api.RateLimitType
import jakarta.validation.ConstraintViolationException
import jakarta.validation.constraints.Pattern
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.eclipse.microprofile.faulttolerance.CircuitBreaker

/**
 * JAX-RS resource exposing the land-route finding API at `/routing/{origin}/{destination}`.
 *
 * Protected by SmallRye Fault Tolerance: rate limiting and circuit breaker.
 * All fault tolerance parameter values are externalized to `application.yaml`
 * using the MicroProfile Fault Tolerance configuration convention.
 */
@Path("/routing")
@Produces(MediaType.APPLICATION_JSON)
class RoutingController(
    private val findRouteUseCase: FindRouteUseCase,
) {
    @GET
    @Path("/{origin}/{destination}")
    @RateLimit(type = RateLimitType.FIXED)
    @CircuitBreaker(
        skipOn = [
            RouteNotFoundException::class,
            ConstraintViolationException::class,
        ],
    )
    fun findRoute(
        @PathParam("origin")
        @Pattern(regexp = "[A-Z]{3}", message = "Must be a valid 3-letter country code")
        origin: String,
        @PathParam("destination")
        @Pattern(regexp = "[A-Z]{3}", message = "Must be a valid 3-letter country code")
        destination: String,
    ): RouteResponse {
        Log.infof("GET /routing/%s/%s", origin, destination)
        val route = findRouteUseCase.findRoute(origin, destination)
        Log.infof("Route %s->%s: %s (%d hops)", origin, destination, route, route.size - 1)
        return RouteResponse(route.toList())
    }
}
