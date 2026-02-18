package cz.pwc.pathfinder.model

import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class RouteNotFoundExceptionTest {
    @Test
    fun `should create exception with message`() {
        val exception = RouteNotFoundException("No route found")
        assertEquals("No route found", exception.message)
    }

    @Test
    fun `should be a RuntimeException`() {
        val exception = RouteNotFoundException("test")
        assertInstanceOf(RuntimeException::class.java, exception)
    }
}
