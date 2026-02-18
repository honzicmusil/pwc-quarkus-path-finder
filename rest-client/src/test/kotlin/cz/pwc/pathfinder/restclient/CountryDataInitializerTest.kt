package cz.pwc.pathfinder.restclient

import com.fasterxml.jackson.databind.ObjectMapper
import cz.pwc.pathfinder.db.entity.CountryEntity
import cz.pwc.pathfinder.db.repository.CountryRepository
import cz.pwc.pathfinder.restclient.init.CountryDataInitializer
import cz.pwc.pathfinder.restclient.loader.CountryDataLoader
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.inject.Instance
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CountryDataInitializerTest {
    private val countryDataLoader = mockk<CountryDataLoader>()
    private val loaderInstance = mockk<Instance<CountryDataLoader>>()
    private val countryRepository = mockk<CountryRepository>()
    private val objectMapper = ObjectMapper()
    private lateinit var initializer: CountryDataInitializer

    @BeforeEach
    fun setUp() {
        every { loaderInstance.get() } returns countryDataLoader
        initializer = CountryDataInitializer(loaderInstance, countryRepository, objectMapper)
    }

    @Test
    fun `should skip when data already present`() {
        every { countryRepository.countAll() } returns 250L

        initializer.loadData()

        verify(exactly = 0) { countryDataLoader.loadCountryData() }
    }

    @Test
    fun `should load and save country data`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } returns
            """
            [
              {
                "cca3": "CZE",
                "name": { "common": "Czech Republic" },
                "borders": ["AUT", "DEU"]
              },
              {
                "cca3": "AUT",
                "name": { "common": "Austria" },
                "borders": ["CZE"]
              }
            ]
            """.trimIndent()
        every { countryRepository.persistEntity(any()) } just Runs

        initializer.loadData()

        verify(exactly = 2) { countryRepository.persistEntity(any<CountryEntity>()) }
    }

    @Test
    fun `should skip entries with missing cca3`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } returns
            """
            [
              {
                "name": { "common": "Unknown" },
                "borders": []
              },
              {
                "cca3": "CZE",
                "name": { "common": "Czech Republic" },
                "borders": ["AUT"]
              }
            ]
            """.trimIndent()
        every { countryRepository.persistEntity(any()) } just Runs

        initializer.loadData()

        verify(exactly = 1) { countryRepository.persistEntity(any<CountryEntity>()) }
    }

    @Test
    fun `should skip entries with missing name`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } returns
            """
            [
              {
                "cca3": "XXX",
                "borders": []
              },
              {
                "cca3": "CZE",
                "name": { "common": "Czech Republic" },
                "borders": []
              }
            ]
            """.trimIndent()
        every { countryRepository.persistEntity(any()) } just Runs

        initializer.loadData()

        verify(exactly = 1) { countryRepository.persistEntity(any<CountryEntity>()) }
    }

    @Test
    fun `should handle load failure gracefully`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } throws RuntimeException("Network error")

        initializer.loadData()

        verify(exactly = 0) { countryRepository.persistEntity(any()) }
    }

    @Test
    fun `onStartup should delegate to loadData`() {
        every { countryRepository.countAll() } returns 250L
        val event = mockk<StartupEvent>()

        initializer.onStartup(event)

        verify(exactly = 1) { countryRepository.countAll() }
        verify(exactly = 0) { countryDataLoader.loadCountryData() }
    }

    @Test
    fun `should handle country with no borders field`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } returns
            """
            [
              {
                "cca3": "AUS",
                "name": { "common": "Australia" }
              }
            ]
            """.trimIndent()
        val entitySlot = slot<CountryEntity>()
        every { countryRepository.persistEntity(capture(entitySlot)) } just Runs

        initializer.loadData()

        verify(exactly = 1) { countryRepository.persistEntity(any<CountryEntity>()) }
        assertEquals("AUS", entitySlot.captured.cca3)
        assertEquals("Australia", entitySlot.captured.name)
        assertTrue(entitySlot.captured.borders.isEmpty())
    }

    @Test
    fun `should skip entries with blank cca3`() {
        every { countryRepository.countAll() } returns 0L
        every { countryDataLoader.loadCountryData() } returns
            """
            [
              {
                "cca3": "",
                "name": { "common": "Blank Code" },
                "borders": []
              },
              {
                "cca3": "CZE",
                "name": { "common": "Czech Republic" },
                "borders": []
              }
            ]
            """.trimIndent()
        every { countryRepository.persistEntity(any()) } just Runs

        initializer.loadData()

        verify(exactly = 1) { countryRepository.persistEntity(any<CountryEntity>()) }
    }
}
