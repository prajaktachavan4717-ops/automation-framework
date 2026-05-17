# ──────────────────────────────────────────────────────────────────
# Feature: Login
# Covers: valid login, invalid login, blank fields
# Tags: @ui @smoke @login
# ──────────────────────────────────────────────────────────────────
@ui @login
Feature: Login Functionality

  Background:
    Given the user opens the login page

  @smoke @positive
  Scenario: Successful login with valid credentials
    When  the user enters username "tomsmith" and password "SuperSecretPassword!"
    And   the user clicks the login button
    Then  the user should be logged in successfully

  @negative
  Scenario: Login with invalid password
    When  the user enters username "tomsmith" and password "wrongpassword"
    And   the user clicks the login button
    Then  an error message "Your password is invalid!" should be displayed

  @negative
  Scenario: Login with invalid username
    When  the user enters username "wronguser" and password "SuperSecretPassword!"
    And   the user clicks the login button
    Then  an error message "Your username is invalid!" should be displayed

  @negative
  Scenario Outline: Login with multiple invalid credential combinations
    When  the user enters username "<username>" and password "<password>"
    And   the user clicks the login button
    Then  an error message "<errorMsg>" should be displayed

    Examples:
      | username   | password             | errorMsg                  |
      | wronguser  | wrongpassword        | Your username is invalid! |
      | tomsmith   | wrongpass            | Your password is invalid! |
      | ""         | SuperSecretPassword! | Your username is invalid! |
