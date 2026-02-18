package cz.pwc.pathfinder.restserver.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

/**
 * Request DTO for route lookups with Jakarta Bean Validation constraints.
 *
 * @property origin ISO 3166-1 alpha-3 origin country code (3 uppercase letters).
 * @property destination ISO 3166-1 alpha-3 destination country code (3 uppercase letters).
 */
data class RouteRequest(
    @field:NotBlank @field:Pattern(regexp = "[A-Z]{3}") val origin: String,
    @field:NotBlank @field:Pattern(regexp = "[A-Z]{3}") val destination: String,
)
