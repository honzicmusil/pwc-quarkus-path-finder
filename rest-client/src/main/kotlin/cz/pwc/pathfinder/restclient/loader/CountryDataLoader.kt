package cz.pwc.pathfinder.restclient.loader

/**
 * Strategy interface for loading raw country JSON data.
 * Implementations include URL-based fetching and classpath resource loading.
 */
interface CountryDataLoader {
    fun loadCountryData(): String
}
