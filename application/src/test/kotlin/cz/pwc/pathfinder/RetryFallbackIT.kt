package cz.pwc.pathfinder

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.QuarkusTestProfile
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import jakarta.ws.rs.core.Response.Status
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.Test

class RetryFallbackTestProfile : QuarkusTestProfile {
    override fun getConfigOverrides(): Map<String, String> =
        mapOf(
            "country-data.source" to "url",
            "country-data.url" to "http://192.0.2.1/countries.json",
            "cz.pwc.pathfinder.restclient.loader.UrlCountryDataLoader/loadCountryData/Retry/maxRetries" to "2",
            "cz.pwc.pathfinder.restclient.loader.UrlCountryDataLoader/loadCountryData/Retry/delay" to "200",
            "cz.pwc.pathfinder.restclient.loader.UrlCountryDataLoader/loadCountryData/CircuitBreaker/requestVolumeThreshold" to "2",
        )
}

@QuarkusTest
@TestProfile(RetryFallbackTestProfile::class)
class RetryFallbackIT {
    @Test
    fun `app should boot with fallback data after URL failure`() {
        // If we reach here the Quarkus context started, meaning:
        //  1. UrlCountryDataLoader.loadCountryData() was called
        //  2. HttpClient failed (unreachable host)
        //  3. @Retry retried up to maxRetries
        //  4. @Fallback invoked fallback()
        //  5. fallback() delegated to ClasspathCountryDataLoader
        //  6. CountryDataInitializer parsed the classpath JSON and saved to DB
        given()
            .`when`().get("/routing/CZE/ITA")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route[0]", equalTo("CZE"))
    }

    @Test
    fun `routing should work normally after fallback`() {
        given()
            .`when`().get("/routing/DEU/FRA")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route[0]", equalTo("DEU"))
    }

    @Test
    fun `no land route should still return 400 after fallback`() {
        given()
            .`when`().get("/routing/CZE/AUS")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from CZE to AUS"))
    }
}
