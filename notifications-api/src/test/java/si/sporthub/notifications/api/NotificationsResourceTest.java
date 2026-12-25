package si.sporthub.notifications.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class NotificationsResourceTest {

    @Test
    void subscriptionFlow_createDuplicateListAndDelete() {
        String targetId = "sport-" + UUID.randomUUID();
        String payload = """
                {"targetType":"SPORT","targetId":"%s"}
                """.formatted(targetId);

        // Create -> 201
        String subId = given()
                .contentType("application/json")
                .body(payload)
                .when().post("/v1/subscriptions")
                .then()
                .statusCode(201)
                .body("targetId", equalTo(targetId))
                .extract().path("id");

        // Duplicate -> 409 Problem
        given()
                .contentType("application/json")
                .body(payload)
                .when().post("/v1/subscriptions")
                .then()
                .statusCode(409)
                .contentType(containsString("application/problem+json"));

        // List includes created subscription
        given()
                .when().get("/v1/subscriptions")
                .then()
                .statusCode(200)
                .body("items.id", hasItem(subId));

        // Delete -> 204
        given()
                .when().delete("/v1/subscriptions/" + subId)
                .then()
                .statusCode(204);

        // Delete again -> 404 Problem
        given()
                .when().delete("/v1/subscriptions/" + subId)
                .then()
                .statusCode(404)
                .contentType(containsString("application/problem+json"));
    }

    @Test
    void listNotifications_returns200() {
        given()
                .when().get("/v1/notifications")
                .then()
                .statusCode(200)
                .body("items", notNullValue());
    }

    @Test
    void markNotificationRead_returns404ProblemForUnknownId() {
        given()
                .when().patch("/v1/notifications/" + UUID.randomUUID() + "/read")
                .then()
                .statusCode(404)
                .contentType(containsString("application/problem+json"));
    }
}
