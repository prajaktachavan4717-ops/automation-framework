package com.automation.api.clients;

import com.automation.config.FrameworkConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Base REST client – wraps RestAssured with sensible defaults.
 *
 * Usage (via subclass or direct):
 *   new RestAssuredClient().get("/posts/1")
 *       .then().statusCode(200).extract().as(Post.class);
 */
public class RestAssuredClient {

    protected static final Logger log = LogManager.getLogger(RestAssuredClient.class);
    private static final FrameworkConfig cfg = FrameworkConfig.getInstance();

    protected final RequestSpecification requestSpec;

    public RestAssuredClient() {
        this(cfg.getApiBaseUrl());
    }

    public RestAssuredClient(String baseUri) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter());

        String token = cfg.getApiAuthToken();
        if (token != null && !token.isBlank()) {
            builder.addHeader("Authorization", "Bearer " + token);
        }

        this.requestSpec = builder.build();
        log.info("API client initialised for: {}", baseUri);
    }

    // ── HTTP methods ──────────────────────────────────────────────────

    public Response get(String endpoint) {
        return RestAssured.given().spec(requestSpec).get(endpoint);
    }

    public Response get(String endpoint, Map<String, ?> queryParams) {
        return RestAssured.given().spec(requestSpec).queryParams(queryParams).get(endpoint);
    }

    public Response post(String endpoint, Object body) {
        return RestAssured.given().spec(requestSpec).body(body).post(endpoint);
    }

    public Response put(String endpoint, Object body) {
        return RestAssured.given().spec(requestSpec).body(body).put(endpoint);
    }

    public Response patch(String endpoint, Object body) {
        return RestAssured.given().spec(requestSpec).body(body).patch(endpoint);
    }

    public Response delete(String endpoint) {
        return RestAssured.given().spec(requestSpec).delete(endpoint);
    }

    // ── Auth overrides ────────────────────────────────────────────────

    public Response getWithAuth(String endpoint, String token) {
        return RestAssured.given().spec(requestSpec)
                .header("Authorization", "Bearer " + token)
                .get(endpoint);
    }

    public Response postWithBasicAuth(String endpoint, Object body, String username, String password) {
        return RestAssured.given().spec(requestSpec)
                .auth().basic(username, password)
                .body(body)
                .post(endpoint);
    }

    // ── Response spec factory ─────────────────────────────────────────

    public static ResponseSpecification expect(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .build();
    }
}
