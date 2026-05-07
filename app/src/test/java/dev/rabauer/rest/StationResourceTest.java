package dev.rabauer.rest;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class StationResourceTest {

    // --- UC-01 / SYS-01 ---

    @Test
    void uc01_sys01_createStation_returns201WithIdAndName() {
        given().contentType(ContentType.JSON)
                .body("""
                        { "name": "Hamburg Hbf" }
                        """)
                .when().post("/api/stations")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Hamburg Hbf"));
    }

    @Test
    void brS01_duplicateName_returns409() {
        String body = "{ \"name\": \"Unique Station 409\" }";
        given().contentType(ContentType.JSON).body(body).when().post("/api/stations");
        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/stations")
                .then().statusCode(409);
    }

    @Test
    void sys01_blankName_returns400() {
        given().contentType(ContentType.JSON)
                .body("{ \"name\": \"\" }")
                .when().post("/api/stations")
                .then().statusCode(400);
    }

    // --- SYS-02 ---

    @Test
    void sys02_listStations_returns200() {
        given().when().get("/api/stations")
                .then().statusCode(200).body("$", instanceOf(java.util.List.class));
    }

    @Test
    void sys02_listStations_containsCreatedStation() {
        given().contentType(ContentType.JSON)
                .body("{ \"name\": \"Bremen Hbf List Test\" }")
                .when().post("/api/stations");

        given().when().get("/api/stations")
                .then().statusCode(200)
                .body("name", hasItem("Bremen Hbf List Test"));
    }

    // --- SYS-03 ---

    @Test
    void sys03_getById_existingStation_returns200() {
        int id = given().contentType(ContentType.JSON)
                .body("{ \"name\": \"Dortmund Hbf Get Test\" }")
                .when().post("/api/stations")
                .then().statusCode(201)
                .extract().path("id");

        given().when().get("/api/stations/" + id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo("Dortmund Hbf Get Test"));
    }

    @Test
    void sys03_getById_unknownId_returns404() {
        given().when().get("/api/stations/9999")
                .then().statusCode(404);
    }
}
