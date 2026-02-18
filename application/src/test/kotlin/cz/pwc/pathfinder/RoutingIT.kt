package cz.pwc.pathfinder

import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured.given
import jakarta.ws.rs.core.Response.Status
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.notNullValue
import org.junit.jupiter.api.Test

@QuarkusTest
class RoutingIT {
    @Test
    fun `should find direct route CZE to AUT`() {
        given()
            .`when`().get("/routing/CZE/AUT")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(2))
            .body("route", contains("CZE", "AUT"))
    }

    @Test
    fun `should find route CZE to ITA with two hops`() {
        given()
            .`when`().get("/routing/CZE/ITA")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(3))
            .body("route", contains("CZE", "AUT", "ITA"))
    }

    @Test
    fun `should find route CZE to PRT`() {
        given()
            .`when`().get("/routing/CZE/PRT")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", contains("CZE", "DEU", "FRA", "ESP", "PRT"))
    }

    @Test
    fun `should find route CZE to LIE`() {
        given()
            .`when`().get("/routing/CZE/LIE")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", contains("CZE", "AUT", "LIE"))
    }

    @Test
    fun `should find route GBR to IRL`() {
        given()
            .`when`().get("/routing/GBR/IRL")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", contains("GBR", "IRL"))
    }

    @Test
    fun `should find direct route AND to ESP`() {
        given()
            .`when`().get("/routing/AND/ESP")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(2))
            .body("route", contains("AND", "ESP"))
    }

    @Test
    fun `should return same country for same origin and destination`() {
        given()
            .`when`().get("/routing/CZE/CZE")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(1))
            .body("route", contains("CZE"))
    }

    @Test
    fun `should find long route USA to ARG`() {
        given()
            .`when`().get("/routing/USA/ARG")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(10))
            .body(
                "route",
                contains("USA", "MEX", "GTM", "HND", "NIC", "CRI", "PAN", "COL", "BRA", "ARG"),
            )
    }

    @Test
    fun `should find route PRT to ZAF`() {
        given()
            .`when`().get("/routing/PRT/ZAF")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(11))
            .body(
                "route",
                contains("PRT", "ESP", "MAR", "DZA", "LBY", "SDN", "CAF", "COD", "AGO", "NAM", "ZAF"),
            )
    }

    @Test
    fun `should find route PRT to KOR`() {
        given()
            .`when`().get("/routing/PRT/KOR")
            .then()
            .statusCode(Status.OK.statusCode)
            .body("route", hasSize<Any>(8))
            .body(
                "route",
                contains("PRT", "ESP", "FRA", "DEU", "POL", "RUS", "PRK", "KOR"),
            )
    }

    @Test
    fun `should return 400 when no land route CZE to AUS`() {
        given()
            .`when`().get("/routing/CZE/AUS")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from CZE to AUS"))
    }

    @Test
    fun `should return 400 when no land route CZE to ISL`() {
        given()
            .`when`().get("/routing/CZE/ISL")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from CZE to ISL"))
    }

    @Test
    fun `should return 400 when no land route ISL to JPN`() {
        given()
            .`when`().get("/routing/ISL/JPN")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from ISL to JPN"))
    }

    @Test
    fun `should return 400 when no land route GBR to CZE`() {
        given()
            .`when`().get("/routing/GBR/CZE")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", notNullValue())
    }

    @Test
    fun `should return 400 when no land route MRT to MDG`() {
        given()
            .`when`().get("/routing/MRT/MDG")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from MRT to MDG"))
    }

    @Test
    fun `should return 400 when no land route PRT to JPN`() {
        given()
            .`when`().get("/routing/PRT/JPN")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from PRT to JPN"))
    }

    @Test
    fun `should return 400 when no land route ARG to GRL`() {
        given()
            .`when`().get("/routing/ARG/GRL")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from ARG to GRL"))
    }

    @Test
    fun `should return 400 when no land route AUS to CHN`() {
        given()
            .`when`().get("/routing/AUS/CHN")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from AUS to CHN"))
    }

    @Test
    fun `should return 400 when no land route ISL to GRL`() {
        given()
            .`when`().get("/routing/ISL/GRL")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from ISL to GRL"))
    }

    @Test
    fun `should return 400 when no land route GRL to DNK`() {
        given()
            .`when`().get("/routing/GRL/DNK")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("No land route found from GRL to DNK"))
    }

    @Test
    fun `should return 400 for unknown origin country`() {
        given()
            .`when`().get("/routing/XXX/CZE")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("Country code 'XXX' not found"))
    }

    @Test
    fun `should return 400 for unknown destination country`() {
        given()
            .`when`().get("/routing/CZE/YYY")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
            .body("message", equalTo("Country code 'YYY' not found"))
    }

    @Test
    fun `should return 400 for lowercase origin`() {
        given()
            .`when`().get("/routing/cze/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for lowercase destination`() {
        given()
            .`when`().get("/routing/CZE/ita")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for numeric origin`() {
        given()
            .`when`().get("/routing/123/AUT")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for too short code`() {
        given()
            .`when`().get("/routing/CZ/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for too long code`() {
        given()
            .`when`().get("/routing/CZEE/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for single letter code`() {
        given()
            .`when`().get("/routing/X/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for two letter code`() {
        given()
            .`when`().get("/routing/XX/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }

    @Test
    fun `should return 400 for two digit code`() {
        given()
            .`when`().get("/routing/12/ITA")
            .then()
            .statusCode(Status.BAD_REQUEST.statusCode)
    }
}
