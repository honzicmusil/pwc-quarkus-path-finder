package cz.pwc.pathfinder.restclient

import cz.pwc.pathfinder.restclient.config.CountryDataConfig
import cz.pwc.pathfinder.restclient.loader.ClasspathCountryDataLoader
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ClasspathCountryDataLoaderTest {
    private val config = mockk<CountryDataConfig>()

    @Test
    fun `should load data from classpath`() {
        every { config.classpathPath() } returns "test-countries.json"
        val loader = ClasspathCountryDataLoader(config)
        val data = loader.loadCountryData()
        assertNotNull(data)
        assertTrue(data.isNotBlank())
    }

    @Test
    fun `should throw when file not found`() {
        every { config.classpathPath() } returns "nonexistent.json"
        val loader = ClasspathCountryDataLoader(config)
        assertThrows(IllegalStateException::class.java) {
            loader.loadCountryData()
        }
    }
}
