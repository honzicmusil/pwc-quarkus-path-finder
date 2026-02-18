package cz.pwc.pathfinder.restclient.loader

import cz.pwc.pathfinder.restclient.config.CountryDataConfig
import io.quarkus.arc.DefaultBean
import io.quarkus.logging.Log
import jakarta.enterprise.context.ApplicationScoped

/**
 * Loads country JSON from a classpath resource (bundled in the JAR).
 * Acts as the default bean and as the fallback when URL fetching fails.
 */
@ApplicationScoped
@DefaultBean
class ClasspathCountryDataLoader(
    private val config: CountryDataConfig,
) : CountryDataLoader {
    override fun loadCountryData(): String {
        val path = config.classpathPath()
        Log.infof("Loading country data from classpath resource: %s", path)
        val stream =
            Thread.currentThread().contextClassLoader.getResourceAsStream(path)
                ?: error("Failed to load country data from classpath: $path")
        return stream.use {
            val bytes = it.readAllBytes()
            Log.infof("Successfully loaded classpath resource (%d bytes)", bytes.size)
            String(bytes, Charsets.UTF_8)
        }
    }
}
