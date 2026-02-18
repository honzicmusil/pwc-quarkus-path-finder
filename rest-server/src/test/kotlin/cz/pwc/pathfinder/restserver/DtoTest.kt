package cz.pwc.pathfinder.restserver

import cz.pwc.pathfinder.restserver.dto.RouteRequest
import cz.pwc.pathfinder.restserver.dto.RouteResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DtoTest {
    @Test
    fun `should create RouteResponse`() {
        val response = RouteResponse(listOf("CZE", "AUT", "ITA"))
        assertEquals(listOf("CZE", "AUT", "ITA"), response.route)
    }

    @Test
    fun `should create RouteRequest`() {
        val request = RouteRequest("CZE", "ITA")
        assertEquals("CZE", request.origin)
        assertEquals("ITA", request.destination)
    }

    @Test
    fun `should support RouteResponse equality`() {
        val response1 = RouteResponse(listOf("CZE", "AUT"))
        val response2 = RouteResponse(listOf("CZE", "AUT"))
        assertEquals(response1, response2)
        assertEquals(response1.hashCode(), response2.hashCode())
    }

    @Test
    fun `should support RouteRequest equality`() {
        val request1 = RouteRequest("CZE", "ITA")
        val request2 = RouteRequest("CZE", "ITA")
        assertEquals(request1, request2)
        assertEquals(request1.hashCode(), request2.hashCode())
    }
}
