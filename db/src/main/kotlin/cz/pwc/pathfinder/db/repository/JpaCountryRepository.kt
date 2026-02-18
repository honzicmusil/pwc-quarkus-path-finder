package cz.pwc.pathfinder.db.repository

import cz.pwc.pathfinder.db.entity.CountryEntity
import io.quarkus.hibernate.orm.panache.kotlin.PanacheRepositoryBase
import jakarta.enterprise.context.ApplicationScoped

/**
 * Panache-based JPA implementation of [CountryRepository].
 * Delegates standard CRUD operations to Hibernate via Panache.
 */
@ApplicationScoped
class JpaCountryRepository : PanacheRepositoryBase<CountryEntity, Long>, CountryRepository {
    override fun findByCca3(cca3: String): CountryEntity? = find("cca3", cca3).firstResult()

    override fun existsByCca3(cca3: String): Boolean = count("cca3", cca3) > 0

    override fun findAllCountries(): List<CountryEntity> = listAll()

    override fun countAll(): Long = count()

    override fun persistEntity(entity: CountryEntity) {
        persist(entity)
    }
}
