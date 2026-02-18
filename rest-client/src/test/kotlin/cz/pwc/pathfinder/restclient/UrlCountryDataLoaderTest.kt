package cz.pwc.pathfinder.restclient

import com.sun.net.httpserver.HttpServer
import cz.pwc.pathfinder.restclient.config.CountryDataConfig
import cz.pwc.pathfinder.restclient.loader.ClasspathCountryDataLoader
import cz.pwc.pathfinder.restclient.loader.UrlCountryDataLoader
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress

class UrlCountryDataLoaderTest {
    private lateinit var server: HttpServer
    private val config = mockk<CountryDataConfig>()
    private val fallbackLoader = mockk<ClasspathCountryDataLoader>()
    private var port: Int = 0

    @BeforeEach
    fun setUp() {
        server = HttpServer.create(InetSocketAddress(0), 0)
        port = server.address.port
    }

    @AfterEach
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun `should fetch data from URL`() {
        val responseBody = """[{"cca3":"CZE","name":{"common":"Czech Republic"},"borders":["AUT"]}]"""
        server.createContext("/countries") { exchange ->
            val bytes = responseBody.toByteArray()
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()

        every { config.url() } returns "http://localhost:$port/countries"
        val loader = UrlCountryDataLoader(config, fallbackLoader)

        val data = loader.loadCountryData()

        assertEquals(responseBody, data)
    }

    @Test
    fun `should throw on empty response`() {
        server.createContext("/countries") { exchange ->
            exchange.sendResponseHeaders(200, 0)
            exchange.responseBody.use { it.write(ByteArray(0)) }
        }
        server.start()

        every { config.url() } returns "http://localhost:$port/countries"
        val loader = UrlCountryDataLoader(config, fallbackLoader)

        assertThrows(IllegalStateException::class.java) {
            loader.loadCountryData()
        }
    }

    @Test
    fun `should throw on blank response`() {
        val responseBody = "   "
        server.createContext("/countries") { exchange ->
            val bytes = responseBody.toByteArray()
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()

        every { config.url() } returns "http://localhost:$port/countries"
        val loader = UrlCountryDataLoader(config, fallbackLoader)

        assertThrows(IllegalStateException::class.java) {
            loader.loadCountryData()
        }
    }

    @Test
    fun `fallback should delegate to classpath loader`() {
        val fallbackData = """[{"cca3":"AUT"}]"""
        every { fallbackLoader.loadCountryData() } returns fallbackData

        every { config.url() } returns "http://localhost:$port/countries"
        val loader = UrlCountryDataLoader(config, fallbackLoader)

        val fallbackMethod = UrlCountryDataLoader::class.java.getDeclaredMethod("fallback")
        fallbackMethod.isAccessible = true
        val result = fallbackMethod.invoke(loader) as String

        assertEquals(fallbackData, result)
    }

    @Test
    fun `should handle large response body`() {
        val largeBody =
            "[" +
                (1..100).joinToString(",") {
                    """{"cca3":"C${it.toString().padStart(2, '0')}","name":{"common":"Country$it"},"borders":[]}"""
                } + "]"
        server.createContext("/countries") { exchange ->
            val bytes = largeBody.toByteArray()
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()

        every { config.url() } returns "http://localhost:$port/countries"
        val loader = UrlCountryDataLoader(config, fallbackLoader)

        val data = loader.loadCountryData()

        assertTrue(data.length > 100)
        assertEquals(largeBody, data)
    }
}
