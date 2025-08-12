package org.bounty.brain.api.integrationtests.swagger;

import static io.restassured.RestAssured.*;

import org.bounty.brain.api.integrationtests.testcontainers.AbstractIntegrationTest;
import org.bounty.brain.api.mock.Constants;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class SwaggerIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("Given the application is up when trying to access the swagger ui page should display it correctly")
    void swaggerUiPage_success() {
        var content = given()
                .basePath("/swagger-ui/index.html")
                .port(Constants.SERVER_PORT)
                .when()
                    .get()
                .then()
                    .statusCode(200)
                .extract()
                    .body()
                    .asString();

        Assertions.assertTrue(content.contains("Swagger UI"));
    }

}
