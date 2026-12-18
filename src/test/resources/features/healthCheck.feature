@healthcheck @smoke @regression
Feature: Health check
  As an API consumer
  I want to confirm the Restful Booker service is up
  So that failures in other features are not caused by an unavailable service

  Scenario: Ping endpoint confirms the API is up and running
    When user calls "HealthCheckAPI" with "GET" http request
    Then the response status code should be 201
    And the response body should be "Created"
    And the response time should be less than 10000 ms
