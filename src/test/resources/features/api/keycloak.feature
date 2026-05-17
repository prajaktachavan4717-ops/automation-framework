@api @keycloak
Feature: Keycloak API Testing

  Background:
    Given the API base URL is configured

  # ================= TOKEN =================

  @smoke @positive
  Scenario: Generate token with valid credentials
    When the user generates token with username "testuser1" and password "Test1234"
    Then the token response status should be 200
    And the token should not be null

  @negative
  Scenario: Generate token with invalid credentials
    When the user generates token with invalid credentials
    Then the login should fail with status 401

  # ================= CREATE =================

  @positive
  Scenario: Create user with valid token
    Given the user has a valid token
    When the user creates a new user
    Then the API response status should be 201

  # ================= READ =================

  @positive
  Scenario: Get all users
    Given the user has a valid token
    When the user fetches all users
    Then the API response status should be 200

  # ================= UPDATE =================

  @positive
  Scenario: Update user
    Given the user has a valid token
    When the user creates a new user
    And the user updates a user
    Then the API response status should be 200

  # ================= DELETE =================

  @positive
  Scenario: Delete user
    Given the user has a valid token
    When the user creates a new user
    And the user deletes a user
    Then the API response status should be 200



    # ================= CLIENT =================

Scenario: Create client
  Given the user has a valid token
  When the user creates a client
  Then the API response status should be 200

Scenario: Get all clients
  Given the user has a valid token
  When the user fetches all clients
  Then the API response status should be 200

Scenario: Update client
  Given the user has a valid token
  When the user creates a client
  And the user updates a client
  Then the API response status should be 200

Scenario: Delete client
  Given the user has a valid token
  When the user creates a client
  And the user deletes a client
  Then the API response status should be 200