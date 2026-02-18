package cz.pwc.pathfinder.model

import java.util.Collections

/**
 * Domain model representing a country with its land borders.
 *
 * @property cca3 ISO 3166-1 alpha-3 country code (e.g. "CZE", "DEU").
 * @property name Common name of the country.
 * @property borders Set of alpha-3 codes of countries sharing a land border.
 */
data class Country(
    val cca3: String,
    val name: String,
    val borders: Set<String> = emptySet(),
) {
    init {
        require(cca3.isNotBlank()) { "cca3 must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
    }

    val immutableBorders: Set<String>
        get() = Collections.unmodifiableSet(borders)
}
