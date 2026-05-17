package com.automation.api.clients;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class KeycloakClient {

    private final String baseUrl = "http://localhost:9091";  // ✅ your port
    private final String realm = "prajakta";                 // ✅ your realm

    public Response getToken(String username, String password) {
        return given()
                .contentType("application/x-www-form-urlencoded")
                .formParam("client_id", "my-app")  
                .formParam("client_secret", "mUIohY4GYCjgCupCqjT42QeGXOQ6PUBs") // ⚠️ check this exists
                .formParam("username", username)
                .formParam("password", password)
                .formParam("grant_type", "password")
        .when()
                .post("http://localhost:9091/realms/prajakta/protocol/openid-connect/token");
    }
}