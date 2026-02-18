package cz.pwc.pathfinder.service

import cz.pwc.pathfinder.db.entity.CountryEntity
import cz.pwc.pathfinder.db.repository.CountryRepository
import cz.pwc.pathfinder.model.exception.RouteNotFoundException
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class RouteServiceTest {
    @MockK
    private lateinit var countryRepository: CountryRepository

    private lateinit var routeService: RouteService

    @BeforeEach
    fun setUp() {
        routeService = RouteService(countryRepository)
    }

    private fun setupCountries() {
        every { countryRepository.findAllCountries() } returns
            listOf(
                CountryEntity("CZE", "Czech Republic", mutableSetOf("AUT", "DEU", "POL", "SVK")),
                CountryEntity("AUT", "Austria", mutableSetOf("CZE", "DEU", "HUN", "ITA", "LIE", "SVK", "SVN", "CHE")),
                CountryEntity("DEU", "Germany", mutableSetOf("AUT", "BEL", "CZE", "DNK", "FRA", "LUX", "NLD", "POL", "CHE")),
                CountryEntity("ITA", "Italy", mutableSetOf("AUT", "FRA", "SMR", "SVN", "CHE", "VAT")),
                CountryEntity("FRA", "France", mutableSetOf("AND", "BEL", "DEU", "ITA", "LUX", "MCO", "ESP", "CHE")),
                CountryEntity("ESP", "Spain", mutableSetOf("AND", "FRA", "GIB", "PRT", "MAR")),
                CountryEntity("PRT", "Portugal", mutableSetOf("ESP")),
                CountryEntity("LIE", "Liechtenstein", mutableSetOf("AUT", "CHE")),
                CountryEntity("POL", "Poland", mutableSetOf("BLR", "CZE", "DEU", "LTU", "RUS", "SVK", "UKR")),
                CountryEntity("SVK", "Slovakia", mutableSetOf("AUT", "CZE", "HUN", "POL", "UKR")),
                CountryEntity("AUS", "Australia", mutableSetOf()),
                CountryEntity("ISL", "Iceland", mutableSetOf()),
                CountryEntity("GBR", "United Kingdom", mutableSetOf("IRL")),
                CountryEntity("IRL", "Ireland", mutableSetOf("GBR")),
            )
        routeService.initAdjacencyMap()
    }

    @Test
    fun `should find direct route`() {
        setupCountries()
        val route = routeService.findRoute("CZE", "AUT")
        assertEquals(listOf("CZE", "AUT"), route)
    }

    @Test
    fun `should find route with two hops`() {
        setupCountries()
        val route = routeService.findRoute("CZE", "ITA")
        assertEquals(listOf("CZE", "AUT", "ITA"), route)
    }

    @Test
    fun `should find route with multiple hops`() {
        setupCountries()
        val route = routeService.findRoute("CZE", "PRT")
        assertEquals(listOf("CZE", "DEU", "FRA", "ESP", "PRT"), route)
    }

    @Test
    fun `should return single element for same origin and destination`() {
        setupCountries()
        val route = routeService.findRoute("CZE", "CZE")
        assertEquals(listOf("CZE"), route)
    }

    @Test
    fun `should throw when no land route exists`() {
        setupCountries()
        val exception =
            assertThrows(RouteNotFoundException::class.java) {
                routeService.findRoute("CZE", "AUS")
            }
        assertEquals("No land route found from CZE to AUS", exception.message)
    }

    @Test
    fun `should throw when origin not found`() {
        setupCountries()
        val exception =
            assertThrows(RouteNotFoundException::class.java) {
                routeService.findRoute("XXX", "CZE")
            }
        assertEquals("Country code 'XXX' not found", exception.message)
    }

    @Test
    fun `should throw when destination not found`() {
        setupCountries()
        val exception =
            assertThrows(RouteNotFoundException::class.java) {
                routeService.findRoute("CZE", "YYY")
            }
        assertEquals("Country code 'YYY' not found", exception.message)
    }

    @Test
    fun `should find route between islands with land borders`() {
        setupCountries()
        val route = routeService.findRoute("GBR", "IRL")
        assertEquals(listOf("GBR", "IRL"), route)
    }

    @Test
    fun `should throw when both countries are isolated islands`() {
        setupCountries()
        val exception =
            assertThrows(RouteNotFoundException::class.java) {
                routeService.findRoute("ISL", "AUS")
            }
        assertEquals("No land route found from ISL to AUS", exception.message)
    }

    @Test
    fun `should find route to Liechtenstein through Austria`() {
        setupCountries()
        val route = routeService.findRoute("CZE", "LIE")
        assertEquals(listOf("CZE", "AUT", "LIE"), route)
    }
}
