@e2e @regression
Feature: Booking end-to-end lifecycle
  A guest's booking goes through its whole life in one flow:
  authenticate, create, read, search, update, partially update, delete, confirm it is gone

  @smoke
  Scenario: Complete booking lifecycle
    # Authenticate
    Given auth payload with valid credentials
    When user calls "AuthAPI" with "POST" http request
    Then the response status code should be 200
    And the auth token is generated and saved

    # Create
    Given a booking payload with the following details:
      | firstname       | Avery     |
      | lastname        | Lifecycle |
      | totalprice      | 640       |
      | depositpaid     | true      |
      | checkin         | today+7   |
      | checkout        | today+10  |
      | additionalneeds | Breakfast |
    When user calls "CreateBookingAPI" with "POST" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/create-booking-response-schema.json"
    And the booking in the response should match the expected booking

    # Read
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 200
    And the booking in the response should match the expected booking

    # Search
    Given the booking search is filtered by the existing booking's name
    When user calls "GetBookingIdsAPI" with "GET" http request
    Then the response status code should be 200
    And the booking id list should contain the current booking

    # Full update
    Given a booking payload with the following details:
      | firstname       | Avery     |
      | lastname        | Lifecycle |
      | totalprice      | 820       |
      | depositpaid     | true      |
      | checkin         | today+7   |
      | checkout        | today+12  |
      | additionalneeds | Dinner    |
    When user calls "UpdateBookingAPI" with "PUT" http request
    Then the response status code should be 200
    And the booking in the response should match the expected booking

    # Partial update
    Given a partial booking payload with the following details:
      | additionalneeds | Late checkout |
      | depositpaid     | false         |
    When user calls "PartialUpdateBookingAPI" with "PATCH" http request
    Then the response status code should be 200
    And the booking in the response should match the expected booking

    # Read back the final state
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/booking-schema.json"
    And the booking in the response should match the expected booking

    # Delete and confirm
    When user calls "DeleteBookingAPI" with "DELETE" http request
    Then the response status code should be 201
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 404
