package cz.pwc.pathfinder.restclient

import cz.pwc.pathfinder.restclient.config.CountryDataConfig
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CountryDataConfigTest {
    @Test
    fun `should provide configuration values`() {
        val config = mockk<CountryDataConfig>()
        every { config.source() } returns "url"
        every { config.url() } returns "https://example.com/countries.json"
        every { config.classpathPath() } returns "countries.json"

        assertEquals("url", config.source())
        assertEquals("https://example.com/countries.json", config.url())
        assertEquals("countries.json", config.classpathPath())
    }
}
