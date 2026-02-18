package cz.pwc.pathfinder.db

import cz.pwc.pathfinder.db.entity.CountryEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CountryEntityTest {
    @Test
    fun `should create entity with all fields`() {
        val borders = mutableSetOf("AUT", "DEU", "POL", "SVK")
        val entity = CountryEntity("CZE", "Czech Republic", borders)
        assertEquals("CZE", entity.cca3)
        assertEquals("Czech Republic", entity.name)
        assertEquals(borders, entity.borders)
        assertNull(entity.id)
    }

    @Test
    fun `should create entity with default values`() {
        val entity = CountryEntity()
        assertEquals("", entity.cca3)
        assertEquals("", entity.name)
        assertTrue(entity.borders.isEmpty())
        assertNull(entity.id)
    }

    @Test
    fun `should set and get id`() {
        val entity = CountryEntity("CZE", "Czech Republic")
        entity.id = 1L
        assertEquals(1L, entity.id)
    }

    @Test
    fun `should return defensive copy of borders`() {
        val borders = mutableSetOf("AUT", "DEU")
        val entity = CountryEntity("CZE", "Czech Republic", borders)
        val copy = entity.getBordersCopy()
        assertEquals(borders, copy)
    }

    @Test
    fun `should handle empty borders`() {
        val entity = CountryEntity("AUS", "Australia", mutableSetOf())
        assertTrue(entity.borders.isEmpty())
        assertTrue(entity.getBordersCopy().isEmpty())
    }

    @Test
    fun `should allow modifying borders`() {
        val entity = CountryEntity("CZE", "Czech Republic", mutableSetOf("AUT"))
        entity.borders.add("DEU")
        assertEquals(2, entity.borders.size)
        assertTrue(entity.borders.contains("DEU"))
    }

    @Test
    fun `should update entity fields via setters`() {
        val entity = CountryEntity("CZE", "Czech Republic", mutableSetOf("AUT"))
        entity.cca3 = "DEU"
        entity.name = "Germany"
        entity.borders = mutableSetOf("AUT", "POL")
        assertEquals("DEU", entity.cca3)
        assertEquals("Germany", entity.name)
        assertEquals(2, entity.borders.size)
    }
}
