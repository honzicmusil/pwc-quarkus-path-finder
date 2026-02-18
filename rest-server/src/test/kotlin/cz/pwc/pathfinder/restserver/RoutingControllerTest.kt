package cz.pwc.pathfinder.restserver

import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import cz.pwc.pathfinder.restserver.controller.RoutingController
import cz.pwc.pathfinder.service.FindRouteUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class RoutingControllerTest {
    private val findRouteUseCase = mockk<FindRouteUseCase>()
    private val controller = RoutingController(findRouteUseCase)

    @Test
    fun `should return route response`() {
        val route = listOf("CZE", "AUT", "ITA")
        every { findRouteUseCase.findRoute("CZE", "ITA") } returns route

        val response = controller.findRoute("CZE", "ITA")

        assertEquals(route, response.route)
        verify(exactly = 1) { findRouteUseCase.findRoute("CZE", "ITA") }
    }

    @Test
    fun `should propagate RouteNotFoundException`() {
        every { findRouteUseCase.findRoute("CZE", "AUS") } throws
            RouteNotFoundException("No land route from CZE to AUS")

        assertThrows(RouteNotFoundException::class.java) {
            controller.findRoute("CZE", "AUS")
        }
    }

    @Test
    fun `should return single hop route`() {
        val route = listOf("CZE", "AUT")
        every { findRouteUseCase.findRoute("CZE", "AUT") } returns route

        val response = controller.findRoute("CZE", "AUT")

        assertEquals(2, response.route.size)
        assertEquals("CZE", response.route.first())
        assertEquals("AUT", response.route.last())
    }

    @Test
    fun `should return same origin and destination`() {
        val route = listOf("CZE")
        every { findRouteUseCase.findRoute("CZE", "CZE") } returns route

        val response = controller.findRoute("CZE", "CZE")

        assertEquals(listOf("CZE"), response.route)
    }
}
