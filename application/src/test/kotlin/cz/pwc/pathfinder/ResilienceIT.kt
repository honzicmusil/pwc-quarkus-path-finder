package cz.pwc.pathfinder

import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured.given
import jakarta.ws.rs.core.Response.Status
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.Test

@QuarkusTest
class ResilienceIT {
    @Test
    fun `should return 400 for route not found without tripping circuit breaker`() {
        // RouteNotFoundException is configured in skipOn, so it should not trip the CB
        repeat(15) {
            given()
                .`when`().get("/routing/CZE/AUS")
                .then()
                .statusCode(Status.BAD_REQUEST.statusCode)
                .body("message", equalTo("No land route found from CZE to AUS"))
        }
    }

    @Test
    fun `should return 400 for validation error without tripping circuit breaker`() {
        // ConstraintViolationException is configured in skipOn
        repeat(15) {
            given()
                .`when`().get("/routing/cz/AUT")
                .then()
                .statusCode(Status.BAD_REQUEST.statusCode)
        }
    }

    @Test
    fun `should still serve valid requests after many business errors`() {
        // After many route-not-found errors, the circuit breaker should NOT be open
        repeat(10) {
            given()
                .`when`().get("/routing/CZE/AUS")
                .then()
                .statusCode(Status.BAD_REQUEST.statusCode)
        }

        // Valid request should still work
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.OK.statusCode)
    }
}
