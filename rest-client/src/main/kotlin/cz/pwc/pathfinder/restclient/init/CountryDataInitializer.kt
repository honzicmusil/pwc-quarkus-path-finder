package cz.pwc.pathfinder.restclient.init

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import cz.pwc.pathfinder.db.entity.CountryEntity
import cz.pwc.pathfinder.db.repository.CountryRepository
import cz.pwc.pathfinder.restclient.loader.CountryDataLoader
import io.quarkus.logging.Log
import io.quarkus.runtime.Quarkus
import io.quarkus.runtime.StartupEvent
import jakarta.annotation.Priority
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes
import jakarta.enterprise.inject.Instance
import jakarta.transaction.Transactional

/**
 * Startup observer that populates the database with country data on first launch.
 *
 * Runs at [Priority] 10 (before [RouteService] at priority 20) during the
 * Quarkus [StartupEvent]. If the `country` table already contains data the
 * import is skipped. If all data sources fail, the application shuts down gracefully.
 */
@ApplicationScoped
class CountryDataInitializer(
    private val countryDataLoader: Instance<CountryDataLoader>,
    private val countryRepository: CountryRepository,
    private val objectMapper: ObjectMapper,
) {
    @Suppress("UnusedParameter")
    fun onStartup(
        @Observes @Priority(10) event: StartupEvent,
    ) {
        loadData()
    }

    @Transactional
    fun loadData() {
        val existingCount = countryRepository.countAll()
        if (existingCount > 0) {
            Log.infof("Country data already present (%d records), skipping initialization", existingCount)
            return
        }

        Log.info("Database is empty, starting country data initialization...")

        val json: String
        try {
            json = countryDataLoader.get().loadCountryData()
        } catch (
            @Suppress("TooGenericExceptionCaught") ex: Exception,
        ) {
            Log.errorf("Failed to load country data. Application will shut down. Cause: %s", ex.message)
            Quarkus.asyncExit(1)
            return
        }

        Log.infof("Country JSON loaded (%d bytes), parsing...", json.length)
        val countries = parseJson(json)
        Log.infof("Parsed %d entries from JSON, persisting to database...", countries.size)

        var saved = 0
        var skipped = 0
        for (node in countries) {
            val cca3 = node.path("cca3").asText(null)
            val name = node.path("name").path("common").asText(null)

            if (cca3.isNullOrBlank() || name.isNullOrBlank()) {
                skipped++
                continue
            }

            val borders = mutableSetOf<String>()
            val bordersNode = node.path("borders")
            if (bordersNode.isArray) {
                for (border in bordersNode) {
                    borders.add(border.asText())
                }
            }

            val entity = CountryEntity(cca3, name, borders)
            countryRepository.persistEntity(entity)
            saved++
        }

        if (skipped > 0) {
            Log.warnf("Skipped %d entries with missing cca3 or name", skipped)
        }
        Log.infof("Country data initialization complete: %d countries saved to database", saved)
    }

    private fun parseJson(json: String): List<JsonNode> {
        return objectMapper.readValue(json, object : TypeReference<List<JsonNode>>() {})
    }
}
