package com.automation.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.List;

/**
 * Reusable assertion helpers for REST API responses.
 */
public class ApiAssertionUtils {

    private static final Logger log = LogManager.getLogger(ApiAssertionUtils.class);

    private ApiAssertionUtils() {}

    public static void assertStatusCode(Response response, int expected) {
        log.info("Asserting status code: expected={} actual={}", expected, response.statusCode());
        Assert.assertEquals(response.statusCode(), expected,
                "Status code mismatch. Body: " + response.body().asPrettyString());
    }

    public static void assertFieldEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        log.info("Asserting field '{}': expected={} actual={}", jsonPath, expected, actual);
        Assert.assertEquals(actual.toString(), expected.toString(),
                "Field '" + jsonPath + "' mismatch");
    }

    public static void assertFieldNotNull(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        Assert.assertNotNull(value, "Field '" + jsonPath + "' should not be null");
    }

    public static void assertListNotEmpty(Response response) {
        List<?> list = response.jsonPath().getList("$");
        Assert.assertFalse(list.isEmpty(), "Response list should not be empty");
        log.info("List size: {}", list.size());
    }

    public static void assertResponseTime(Response response, long maxMillis) {
        long actual = response.time();
        log.info("Response time: {}ms (max: {}ms)", actual, maxMillis);
        Assert.assertTrue(actual <= maxMillis,
                "Response time " + actual + "ms exceeded max " + maxMillis + "ms");
    }

    public static void assertContentType(Response response, String expected) {
        Assert.assertTrue(response.contentType().contains(expected),
                "Content-Type '" + response.contentType() + "' does not contain '" + expected + "'");
    }

    public static void assertHeaderPresent(Response response, String headerName) {
        Assert.assertNotNull(response.header(headerName),
                "Header '" + headerName + "' not found in response");
    }

    public static void assertBodyContains(Response response, String text) {
        Assert.assertTrue(response.body().asString().contains(text),
                "Response body does not contain: " + text);
    }
}
