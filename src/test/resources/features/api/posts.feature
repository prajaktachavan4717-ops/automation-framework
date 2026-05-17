# ──────────────────────────────────────────────────────────────────
# Feature: Posts API
# Base URL: https://jsonplaceholder.typicode.com
# Tags: @api @smoke @posts
# ──────────────────────────────────────────────────────────────────
@api @posts
Feature: Posts API - CRUD Operations

  Background:
    Given the API base URL is configured

  # ── GET ────────────────────────────────────────────────────────

  @smoke @get
  Scenario: Get all posts returns a non-empty list
    When  the user sends GET request to "/posts"
    Then  the response status code should be 200
    And   the response should contain a non-empty list
    And   the response content type should be "application/json"

  @smoke @get
  Scenario: Get a post by valid ID returns correct data
    When  the user sends GET request to posts endpoint with id 1
    Then  the response status code should be 200
    And   the response body should contain field "id" with value "1"
    And   the response body should contain field "userId" with value "1"

  @get
  Scenario: Get a post response time is acceptable
    When  the user sends GET request to posts endpoint with id 1
    Then  the response status code should be 200
    And   the response time should be less than 3000 milliseconds

  @get @negative
  Scenario: Get a non-existent post returns 404
    When  the user sends GET request to "/posts/9999"
    Then  the response status code should be 404

  # ── POST ───────────────────────────────────────────────────────

  @smoke @post
  Scenario: Create a new post successfully
    Given a post payload with userId 1, title "My New Post" and body "This is the post body"
    When  the user sends POST request to "/posts"
    Then  the response status code should be 201
    And   the response body should have id field not null
    And   the response body should contain field "title" with value "My New Post"

  # ── PUT ────────────────────────────────────────────────────────

  @put
  Scenario: Update a post successfully
    Given a post payload with userId 1, title "Updated Title" and body "Updated body content"
    When  the user sends PUT request to posts endpoint with id 1
    Then  the response status code should be 200
    And   the response body should contain field "title" with value "Updated Title"

  # ── DELETE ─────────────────────────────────────────────────────

  @delete
  Scenario: Delete a post successfully
    When  the user sends DELETE request to posts endpoint with id 1
    Then  the response status code should be 200
