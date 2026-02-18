package cz.pwc.pathfinder.db.repository

import cz.pwc.pathfinder.db.entity.CountryEntity

/**
 * Repository interface for [CountryEntity] persistence operations.
 * Decouples the service layer from the concrete JPA implementation.
 */
interface CountryRepository {
    fun findByCca3(cca3: String): CountryEntity?

    fun findAllCountries(): List<CountryEntity>

    fun existsByCca3(cca3: String): Boolean

    fun countAll(): Long

    fun persistEntity(entity: CountryEntity)
}
