@auth @regression
Feature: Authentication - CreateToken
  POST /auth returns a token that is required for PUT, PATCH and DELETE on /booking/{id}

  @smoke
  Scenario: Generate an auth token with valid credentials
    Given auth payload with valid credentials
    When user calls "AuthAPI" with "POST" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/auth-response-schema.json"
    And the auth token is generated and saved

  Scenario Outline: Token is not generated for invalid credentials - <case>
    Given auth payload with username "<username>" and password "<password>"
    When user calls "AuthAPI" with "POST" http request
    Then the response status code should be 200
    And "reason" in response body is "Bad credentials"

    Examples:
      | case              | username | password    |
      | wrong password    | admin    | wrongpass   |
      | unknown user      | nobody   | password123 |
      | empty credentials |          |             |
