package cz.pwc.pathfinder.restclient.loader

import cz.pwc.pathfinder.restclient.config.CountryDataConfig
import io.quarkus.arc.lookup.LookupIfProperty
import io.quarkus.logging.Log
import io.smallrye.faulttolerance.api.ExponentialBackoff
import jakarta.enterprise.context.ApplicationScoped
import org.eclipse.microprofile.faulttolerance.CircuitBreaker
import org.eclipse.microprofile.faulttolerance.Fallback
import org.eclipse.microprofile.faulttolerance.Retry
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Fetches country JSON from a remote URL using [java.net.http.HttpClient].
 *
 * Protected by MicroProfile Fault Tolerance annotations whose values are
 * externalized to `application.yaml`. On failure the [ClasspathCountryDataLoader]
 * fallback is invoked automatically.
 */
@ApplicationScoped
@LookupIfProperty(name = "country-data.source", stringValue = "url", lookupIfMissing = true)
class UrlCountryDataLoader(
    private val config: CountryDataConfig,
    private val fallbackLoader: ClasspathCountryDataLoader,
) : CountryDataLoader {
    private val httpClient: HttpClient =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build()

    @Retry(retryOn = [Exception::class])
    @ExponentialBackoff
    @CircuitBreaker
    @Fallback(fallbackMethod = "fallback")
    override fun loadCountryData(): String {
        Log.infof("Fetching country data from URL: %s", config.url())
        val request =
            HttpRequest.newBuilder()
                .uri(URI.create(config.url()))
                .GET()
                .build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        val data = response.body()
        check(!data.isNullOrBlank()) { "Empty response from country data URL" }
        Log.infof("Successfully fetched country data (%d bytes)", data.length)
        return data
    }

    @Suppress("unused")
    private fun fallback(): String {
        Log.warn("URL fetch failed, falling back to classpath loader")
        return fallbackLoader.loadCountryData()
    }
}
