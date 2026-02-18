package cz.pwc.pathfinder.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CountryTest {
    @Test
    fun `should create country with borders`() {
        val country = Country("CZE", "Czech Republic", setOf("AUT", "DEU", "POL", "SVK"))
        assertEquals("CZE", country.cca3)
        assertEquals("Czech Republic", country.name)
        assertEquals(setOf("AUT", "DEU", "POL", "SVK"), country.borders)
    }

    @Test
    fun `should create country without borders`() {
        val country = Country("AUS", "Australia")
        assertEquals("AUS", country.cca3)
        assertEquals("Australia", country.name)
        assertTrue(country.borders.isEmpty())
    }

    @Test
    fun `should create country with explicit empty borders`() {
        val country = Country("ISL", "Iceland", emptySet())
        assertTrue(country.borders.isEmpty())
    }

    @Test
    fun `should throw on blank cca3`() {
        assertThrows(IllegalArgumentException::class.java) {
            Country("", "Test")
        }
    }

    @Test
    fun `should throw on blank name`() {
        assertThrows(IllegalArgumentException::class.java) {
            Country("TST", "")
        }
    }

    @Test
    fun `should return immutable borders`() {
        val borders = mutableSetOf("AUT", "DEU")
        val country = Country("CZE", "Czech Republic", borders)
        val immutable = country.immutableBorders
        assertThrows(UnsupportedOperationException::class.java) {
            (immutable as MutableSet).add("POL")
        }
    }

    @Test
    fun `should support equality`() {
        val country1 = Country("CZE", "Czech Republic", setOf("AUT"))
        val country2 = Country("CZE", "Czech Republic", setOf("AUT"))
        assertEquals(country1, country2)
        assertEquals(country1.hashCode(), country2.hashCode())
    }
}
