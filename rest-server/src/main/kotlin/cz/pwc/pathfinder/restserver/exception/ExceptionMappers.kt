package cz.pwc.pathfinder.restserver.exception

import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import io.quarkus.logging.Log
import io.smallrye.faulttolerance.api.RateLimitException
import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException

/**
 * Structured JSON error response returned by all exception mappers.
 *
 * @property status HTTP status code.
 * @property message Human-readable error description.
 */
data class ErrorResponse(val status: Int, val message: String?)

/** Maps [RouteNotFoundException] to HTTP 400 Bad Request. */
@Provider
class RouteNotFoundExceptionMapper : ExceptionMapper<RouteNotFoundException> {
    override fun toResponse(exception: RouteNotFoundException): Response {
        Log.debugf("Route not found: %s", exception.message)
        return Response.status(Response.Status.BAD_REQUEST)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.BAD_REQUEST.statusCode, exception.message))
            .build()
    }
}

/** Maps [ConstraintViolationException] to HTTP 400 Bad Request. */
@Provider
class ConstraintViolationExceptionMapper : ExceptionMapper<ConstraintViolationException> {
    override fun toResponse(exception: ConstraintViolationException): Response {
        Log.debugf("Validation failed: %s", exception.message)
        return Response.status(Response.Status.BAD_REQUEST)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.BAD_REQUEST.statusCode, exception.message))
            .build()
    }
}

/** Maps [RateLimitException] to HTTP 429 Too Many Requests. */
@Provider
class RateLimitExceptionMapper : ExceptionMapper<RateLimitException> {
    override fun toResponse(exception: RateLimitException): Response {
        Log.warnf("Rate limit exceeded: %s", exception.message)
        return Response.status(Response.Status.TOO_MANY_REQUESTS.statusCode)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.TOO_MANY_REQUESTS.statusCode, "Rate limit exceeded"))
            .build()
    }
}

/** Maps [CircuitBreakerOpenException] to HTTP 503 Service Unavailable. */
@Provider
class CircuitBreakerOpenExceptionMapper : ExceptionMapper<CircuitBreakerOpenException> {
    override fun toResponse(exception: CircuitBreakerOpenException): Response {
        Log.warnf("Circuit breaker open: %s", exception.message)
        return Response.status(Response.Status.SERVICE_UNAVAILABLE)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.SERVICE_UNAVAILABLE.statusCode, "Service temporarily unavailable"))
            .build()
    }
}

/** Maps JAX-RS [NotFoundException] to HTTP 404 Not Found with JSON body. */
@Provider
class NotFoundExceptionMapper : ExceptionMapper<NotFoundException> {
    override fun toResponse(exception: NotFoundException): Response {
        return Response.status(Response.Status.NOT_FOUND)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.NOT_FOUND.statusCode, exception.message))
            .build()
    }
}

/** Catch-all mapper converting unhandled exceptions to HTTP 500 Internal Server Error. */
@Provider
class GeneralExceptionMapper : ExceptionMapper<Exception> {
    override fun toResponse(exception: Exception): Response {
        Log.errorf("Unexpected error: %s", exception.message)
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(ErrorResponse(Response.Status.INTERNAL_SERVER_ERROR.statusCode, "Internal server error"))
            .build()
    }
}
