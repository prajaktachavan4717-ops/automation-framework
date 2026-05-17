package com.automation.api.steps;

import com.automation.api.clients.PostApiClient;
import com.automation.api.models.Post;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * Cucumber step definitions for the Posts API feature.
 */
public class PostApiSteps {

    private static final Logger log = LogManager.getLogger(PostApiSteps.class);

    private final PostApiClient client = new PostApiClient();
    private Response response;
    private Post     requestBody;

    // ── Given ─────────────────────────────────────────────────────────

    // @Given("the API base URL is configured")
    // public void apiBaseConfigured() {
    //     log.info("API client ready: {}", client.getClass().getSimpleName());
    // }

    @Given("a post payload with userId {int}, title {string} and body {string}")
    public void buildPostPayload(int userId, String title, String body) {
        requestBody = Post.builder().userId(userId).title(title).body(body).build();
        log.info("Request payload built: {}", requestBody);
    }

    // ── When ──────────────────────────────────────────────────────────

    @When("the user sends GET request to {string}")
    public void sendGet(String endpoint) {
        response = client.get(endpoint);
        log.info("GET {} -> {}", endpoint, response.statusCode());
    }

    @When("the user sends GET request to posts endpoint with id {int}")
    public void sendGetById(int id) {
        response = client.getPostById(id);
        log.info("GET /posts/{} -> {}", id, response.statusCode());
    }

    @When("the user sends POST request to {string}")
    public void sendPost(String endpoint) {
        response = client.post(endpoint, requestBody);
        log.info("POST {} -> {}", endpoint, response.statusCode());
    }

    @When("the user sends PUT request to posts endpoint with id {int}")
    public void sendPut(int id) {
        response = client.updatePost(id, requestBody);
        log.info("PUT /posts/{} -> {}", id, response.statusCode());
    }

    @When("the user sends DELETE request to posts endpoint with id {int}")
    public void sendDelete(int id) {
        response = client.deletePost(id);
        log.info("DELETE /posts/{} -> {}", id, response.statusCode());
    }

    // ── Then ──────────────────────────────────────────────────────────

    @Then("the response status code should be {int}")
    public void verifyStatusCode(int expected) {
        Assert.assertEquals(response.statusCode(), expected,
                "Status code mismatch. Body: " + response.body().asString());
    }

    @Then("the response body should contain field {string} with value {string}")
    public void verifyFieldValue(String field, String value) {
        String actual = response.jsonPath().getString(field);
        Assert.assertEquals(actual, value,
                "Field '" + field + "' mismatch. Expected: " + value + " Actual: " + actual);
    }

    @Then("the response should contain a non-empty list")
    public void verifyNonEmptyList() {
        int size = response.jsonPath().getList("$").size();
        Assert.assertTrue(size > 0, "Response list is empty");
        log.info("Response list size: {}", size);
    }

    @Then("the response body should have id field not null")
    public void verifyIdNotNull() {
        Assert.assertNotNull(response.jsonPath().get("id"),
                "Response 'id' field is null");
    }

    @Then("the response time should be less than {int} milliseconds")
    public void verifyResponseTime(int maxMs) {
        long actual = response.time();
        Assert.assertTrue(actual < maxMs,
                "Response time " + actual + "ms exceeded limit " + maxMs + "ms");
    }

    @Then("the response content type should be {string}")
    public void verifyContentType(String expectedCt) {
        Assert.assertTrue(response.contentType().contains(expectedCt),
                "Content-Type mismatch: " + response.contentType());
    }
}
