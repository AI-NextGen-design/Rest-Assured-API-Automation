@booking @negative @regression
Feature: Booking negative scenarios
  Error handling of the /booking resource

  Scenario: Updating a booking without authentication is forbidden
    Given an existing booking
    And user is not authenticated
    And a booking payload with random details
    When user calls "UpdateBookingAPI" with "PUT" http request
    Then the response status code should be 403
    And the response body should be "Forbidden"

  Scenario: Partially updating a booking with an invalid token is forbidden
    Given an existing booking
    And user uses the token "invalid-token-123"
    And a partial booking payload with the following details:
      | firstname | Hacker |
    When user calls "PartialUpdateBookingAPI" with "PATCH" http request
    Then the response status code should be 403
    And the response body should be "Forbidden"

  Scenario: Deleting a booking without authentication is forbidden and keeps the booking
    Given an existing booking
    And user is not authenticated
    When user calls "DeleteBookingAPI" with "DELETE" http request
    Then the response status code should be 403
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 200
    And the booking in the response should match the expected booking

  Scenario: Getting a booking that does not exist returns Not Found
    Given a booking id that does not exist
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 404
    And the response body should be "Not Found"

  Scenario: Getting a booking with an unsupported Accept header is rejected
    Given an existing booking
    And request header "Accept" is "text/plain"
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 418

  Scenario: Creating a booking with missing mandatory fields fails
    Given a partial booking payload with the following details:
      | firstname | OnlyFirstName |
    When user calls "CreateBookingAPI" with "POST" http request
    Then the response status code should be 500
