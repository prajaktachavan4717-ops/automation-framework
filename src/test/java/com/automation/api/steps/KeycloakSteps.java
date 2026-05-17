package com.automation.api.steps;
import com.automation.api.clients.KeycloakClient;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;

import static io.restassured.RestAssured.given;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;



public class KeycloakSteps {

    KeycloakClient client = new KeycloakClient();

    private Response tokenResponse;
    private Response apiResponse;
    private String token;
    private String userId;
    private String clientId; 

    // ================= BASE URL =================

    @Given("the API base URL is configured")
    public void setupBaseUrl() {
        RestAssured.baseURI = "http://localhost:8081";
    }

    // ================= TOKEN =================

    @When("the user generates token with username {string} and password {string}")
    public void generateToken(String username, String password) {
        tokenResponse = client.getToken(username, password);
        tokenResponse.prettyPrint();
    }

    @Then("the token response status should be {int}")
    public void verifyTokenStatus(int status) {
        Assert.assertEquals(tokenResponse.statusCode(), status);
    }

    @Then("the token should not be null")
    public void verifyTokenNotNull() {
        token = tokenResponse.jsonPath().getString("access_token");
        Assert.assertNotNull(token);
        System.out.println("Token: " + token);
    }

    // ================= NEGATIVE =================

    @When("the user generates token with invalid credentials")
    public void invalidLogin() {
        tokenResponse = client.getToken("wrongUser", "wrongPass");
    }

    @Then("the login should fail with status {int}")
    public void verifyInvalidLogin(int status) {
        Assert.assertEquals(tokenResponse.statusCode(), status);
    }

    // ================= VALID TOKEN =================

    @Given("the user has a valid token")
    public void getValidToken() {

        tokenResponse = client.getToken("testuser1", "Test1234");

        Assert.assertEquals(tokenResponse.statusCode(), 200);

        token = tokenResponse.jsonPath().getString("access_token");

        Assert.assertNotNull(token);

        System.out.println("Valid Token: " + token);
    }

    // ================= CREATE USER =================

   @When("the user creates a new user")
public void createUser() {

    String username = "riya_" + System.currentTimeMillis();

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
                    .queryParam("username", username)
                    .queryParam("password", "riya23")
            .when()
                    .post("/api/keycloak/users");

    System.out.println("CREATE Response: " + apiResponse.asString());

    // ✅ IMPORTANT: Fetch userId from GET API
    fetchUserId(username);

    System.out.println("Created User ID: " + userId);

    Assert.assertNotNull(userId, "User ID is NULL!");
}




private void fetchUserId(String username) {

    Response response =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .get("/api/keycloak/users");

    List<Map<String, Object>> users = response.jsonPath().getList("");

    for (Map<String, Object> user : users) {
        if (user.get("username").equals(username)) {
            userId = user.get("id").toString();
            break;
        }
    }

    if (userId == null) {
        throw new RuntimeException("User not found after creation!");
    }
}

    private void fetchClientInternalId(String name) {

    Response response =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .get("/api/keycloak/clients");

    List<Map<String, Object>> clients = response.jsonPath().getList("");

    for (Map<String, Object> c : clients) {

        if (c.get("clientId").equals(name)) {
            clientId = c.get("id").toString();   // ✅ REAL KEYCLOAK ID
            break;
        }
    }

    if (clientId == null) {
        throw new RuntimeException("Client not found!");
    }

    System.out.println("REAL CLIENT ID: " + clientId);
}
    // ================= GET USERS =================

    @When("the user fetches all users")
    public void getAllUsers() {

        apiResponse =
                given()
                        .header("Authorization", "Bearer " + token)
                .when()
                        .get("/api/keycloak/users");

        System.out.println("GET Users: " + apiResponse.asString());
    }

    // ================= UPDATE USER =================
@When("the user updates a user")
public void updateUser() {

    Assert.assertNotNull(userId, "User ID is NULL!");

    String newUsername = "updated_" + System.currentTimeMillis();

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .put("/api/keycloak/users/" + userId + "/" + newUsername);

    System.out.println("UPDATE Response: " + apiResponse.asString());
}
    // ================= DELETE USER =================

    @When("the user deletes a user")
    public void deleteUser() {

        Assert.assertNotNull(userId, "User ID is NULL!");

        apiResponse =
                given()
                        .header("Authorization", "Bearer " + token)
                .when()
                        .delete("/api/keycloak/users/" + userId);

        System.out.println("DELETE Response: " + apiResponse.asString());
    }

    // ================= CLIENT APIs =================

// CREATE CLIENT
@When("the user creates a client")
public void createClient() {

    String clientName = "client_" + System.currentTimeMillis();

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
                    .queryParam("clientName", clientName)
            .when()
                    .post("/api/keycloak/clients");

    System.out.println("CREATE CLIENT: " + apiResponse.asString());

    // ✅ IMPORTANT FIX: get real ID
    fetchClientInternalId(clientName);

    Assert.assertEquals(apiResponse.statusCode(), 200);
}

// GET CLIENTS
@When("the user fetches all clients")
public void getAllClients() {

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .get("/api/keycloak/clients");

    System.out.println("GET CLIENTS: " + apiResponse.asString());

    Assert.assertEquals(apiResponse.statusCode(), 200);
}


// UPDATE CLIENT
@When("the user updates a client")
public void updateClient() {

    Assert.assertNotNull(clientId, "Client ID is NULL!");

    String newName = "updated_" + System.currentTimeMillis();

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .put("/api/keycloak/clients/" + clientId + "/" + newName);

    System.out.println("UPDATE CLIENT: " + apiResponse.asString());

    Assert.assertEquals(apiResponse.statusCode(), 200);
}

// DELETE CLIENT
@When("the user deletes a client")
public void deleteClient() {

    Assert.assertNotNull(clientId, "Client ID is NULL!");

    apiResponse =
            given()
                    .header("Authorization", "Bearer " + token)
            .when()
                    .delete("/api/keycloak/clients/" + clientId);

    System.out.println("DELETE CLIENT: " + apiResponse.asString());

    Assert.assertEquals(apiResponse.statusCode(), 200);
}
    // ================= COMMON ASSERT =================

    @Then("the API response status should be {int}")
    public void verifyApiStatus(int status) {
        Assert.assertEquals(apiResponse.statusCode(), status);
    }
}