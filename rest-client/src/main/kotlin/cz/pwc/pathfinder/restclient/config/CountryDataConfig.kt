package cz.pwc.pathfinder.restclient.config

import io.smallrye.config.ConfigMapping
import io.smallrye.config.WithDefault
import io.smallrye.config.WithName

/**
 * SmallRye Config mapping for the `country-data` configuration prefix.
 * Controls how the application loads the initial country JSON dataset.
 */
@ConfigMapping(prefix = "country-data")
interface CountryDataConfig {
    @WithDefault("url")
    fun source(): String

    fun url(): String

    @WithName("classpath-path")
    @WithDefault("countries.json")
    fun classpathPath(): String
}
