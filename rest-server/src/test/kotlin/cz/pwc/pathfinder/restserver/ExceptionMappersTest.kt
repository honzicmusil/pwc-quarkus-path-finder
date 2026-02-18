package cz.pwc.pathfinder.restserver

import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import cz.pwc.pathfinder.restserver.exception.CircuitBreakerOpenExceptionMapper
import cz.pwc.pathfinder.restserver.exception.ConstraintViolationExceptionMapper
import cz.pwc.pathfinder.restserver.exception.ErrorResponse
import cz.pwc.pathfinder.restserver.exception.GeneralExceptionMapper
import cz.pwc.pathfinder.restserver.exception.NotFoundExceptionMapper
import cz.pwc.pathfinder.restserver.exception.RateLimitExceptionMapper
import cz.pwc.pathfinder.restserver.exception.RouteNotFoundExceptionMapper
import io.smallrye.faulttolerance.api.RateLimitException
import jakarta.validation.ConstraintViolationException
import jakarta.ws.rs.NotFoundException
import jakarta.ws.rs.core.MediaType
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class ExceptionMappersTest {
    @Test
    fun `RouteNotFoundException should return 400`() {
        val mapper = RouteNotFoundExceptionMapper()
        val response = mapper.toResponse(RouteNotFoundException("No land route found from CZE to AUS"))
        assertEquals(400, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(400, entity.status)
        assertEquals("No land route found from CZE to AUS", entity.message)
    }

    @Test
    fun `ConstraintViolationException should return 400`() {
        val mapper = ConstraintViolationExceptionMapper()
        val exception = ConstraintViolationException("Validation failed", emptySet())
        val response = mapper.toResponse(exception)
        assertEquals(400, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(400, entity.status)
    }

    @Test
    fun `RateLimitException should return 429`() {
        val mapper = RateLimitExceptionMapper()
        val exception = RateLimitException("limit exceeded")
        val response = mapper.toResponse(exception)
        assertEquals(429, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(429, entity.status)
        assertEquals("Rate limit exceeded", entity.message)
    }

    @Test
    fun `CircuitBreakerOpenException should return 503`() {
        val mapper = CircuitBreakerOpenExceptionMapper()
        val exception = CircuitBreakerOpenException("circuit open")
        val response = mapper.toResponse(exception)
        assertEquals(503, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(503, entity.status)
        assertEquals("Service temporarily unavailable", entity.message)
    }

    @Test
    fun `NotFoundException should return 404`() {
        val mapper = NotFoundExceptionMapper()
        val exception = NotFoundException("Not found")
        val response = mapper.toResponse(exception)
        assertEquals(404, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(404, entity.status)
    }

    @Test
    fun `General exception should return 500`() {
        val mapper = GeneralExceptionMapper()
        val response = mapper.toResponse(RuntimeException("unexpected"))
        assertEquals(500, response.status)
        assertEquals(MediaType.APPLICATION_JSON_TYPE, response.mediaType)
        val entity = response.entity as ErrorResponse
        assertEquals(500, entity.status)
        assertEquals("Internal server error", entity.message)
    }

    @Test
    fun `ErrorResponse should support equality`() {
        val error1 = ErrorResponse(400, "Not found")
        val error2 = ErrorResponse(400, "Not found")
        assertEquals(error1, error2)
        assertEquals(error1.hashCode(), error2.hashCode())
    }

    @Test
    fun `ErrorResponse should detect inequality`() {
        val error1 = ErrorResponse(400, "Bad request")
        val error2 = ErrorResponse(500, "Server error")
        assertNotEquals(error1, error2)
    }

    @Test
    fun `ErrorResponse should provide properties`() {
        val error = ErrorResponse(404, "Resource not found")
        assertEquals(404, error.status)
        assertEquals("Resource not found", error.message)
    }

    @Test
    fun `ErrorResponse should handle null message`() {
        val error = ErrorResponse(500, null)
        assertEquals(500, error.status)
        assertEquals(null, error.message)
    }

    @Test
    fun `ErrorResponse toString should contain fields`() {
        val error = ErrorResponse(400, "test")
        val str = error.toString()
        assert(str.contains("400"))
        assert(str.contains("test"))
    }

    @Test
    fun `ErrorResponse copy should create modified copy`() {
        val error = ErrorResponse(400, "original")
        val copy = error.copy(status = 500)
        assertEquals(500, copy.status)
        assertEquals("original", copy.message)
    }
}
