package cz.pwc.pathfinder.db.entity

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table

/**
 * JPA entity mapped to the `country` table. Borders are stored in a separate
 * `country_border` collection table and eagerly loaded.
 *
 * @property cca3 ISO 3166-1 alpha-3 country code.
 * @property name Common country name.
 * @property borders Mutable set of neighbouring country codes.
 */
@Entity
@Table(name = "country")
class CountryEntity(
    @Column(name = "cca3", nullable = false, unique = true, length = 3)
    var cca3: String = "",
    @Column(name = "name", nullable = false, length = 100)
    var name: String = "",
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "country_border",
        joinColumns = [JoinColumn(name = "country_id")],
    )
    @Column(name = "border_cca3", length = 3)
    var borders: MutableSet<String> = mutableSetOf(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    fun getBordersCopy(): Set<String> = HashSet(borders)
}
