package cz.pwc.pathfinder

import io.quarkus.test.junit.QuarkusTest
import io.quarkus.test.junit.QuarkusTestProfile
import io.quarkus.test.junit.TestProfile
import io.restassured.RestAssured.given
import jakarta.ws.rs.core.Response.Status
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestMethodOrder

class RateLimiterTestProfile : QuarkusTestProfile {
    override fun getConfigOverrides(): Map<String, String> =
        mapOf(
            "cz.pwc.pathfinder.restserver.controller.RoutingController/findRoute/RateLimit/value" to "1",
            "cz.pwc.pathfinder.restserver.controller.RoutingController/findRoute/RateLimit/window" to "2",
            "cz.pwc.pathfinder.restserver.controller.RoutingController/findRoute/RateLimit/windowUnit" to "SECONDS",
        )
}

@QuarkusTest
@TestProfile(RateLimiterTestProfile::class)
@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
class RateLimiterIT {
    @Test
    @Order(1)
    fun `should return 429 when rate limit exceeded`() {
        // the first request consumes the single permit
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.OK.statusCode)

        // second request within the same 2s window — no permits left
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.TOO_MANY_REQUESTS.statusCode)
            .body("status", equalTo(Status.TOO_MANY_REQUESTS.statusCode))
            .body("message", equalTo("Rate limit exceeded"))
    }

    @Test
    @Order(2)
    fun `should recover after rate limit resets`() {
        // wait for a fresh 2s window so the permit is replenished
        Thread.sleep(2100)

        // new permit available — request should succeed
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.OK.statusCode)

        // permit consumed — next request in the same window fails
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.TOO_MANY_REQUESTS.statusCode)

        // wait again and prove recovery
        Thread.sleep(2100)
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.OK.statusCode)
    }
}
