@booking @regression
Feature: Booking CRUD operations
  Each operation of the /booking resource tested on its own

  @smoke
  Scenario Outline: Create a booking for <firstname> <lastname>
    Given a booking payload with the following details:
      | firstname       | <firstname>       |
      | lastname        | <lastname>        |
      | totalprice      | <totalprice>      |
      | depositpaid     | <depositpaid>     |
      | checkin         | <checkin>         |
      | checkout        | <checkout>        |
      | additionalneeds | <additionalneeds> |
    When user calls "CreateBookingAPI" with "POST" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/create-booking-response-schema.json"
    And "bookingid" in response body should not be empty
    And "booking.firstname" in response body is "<firstname>"
    And the booking in the response should match the expected booking

    Examples:
      | firstname | lastname | totalprice | depositpaid | checkin    | checkout   | additionalneeds |
      | Jim       | Brown    | 111        | true        | today+10   | today+15   | Breakfast       |
      | Sally     | Ericsson | 2450       | false       | 2027-06-01 | 2027-06-14 | Late checkout   |

  Scenario: Create a booking with random data
    Given a booking payload with random details
    When user calls "CreateBookingAPI" with "POST" http request
    Then the response status code should be 200
    And the booking in the response should match the expected booking

  @smoke
  Scenario: Get all booking ids
    When user calls "GetBookingIdsAPI" with "GET" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/booking-ids-schema.json"
    And the booking id list should not be empty

  Scenario: Filter booking ids by guest name
    Given an existing booking
    And the booking search is filtered by the existing booking's name
    When user calls "GetBookingIdsAPI" with "GET" http request
    Then the response status code should be 200
    And the booking id list should contain the current booking

  @smoke
  Scenario: Get a booking by id
    Given an existing booking
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/booking-schema.json"
    And the booking in the response should match the expected booking

  Scenario Outline: Update a booking using <auth>
    Given an existing booking
    And user is authenticated with <auth>
    And a booking payload with the following details:
      | firstname       | Updated    |
      | lastname        | Guest      |
      | totalprice      | 999        |
      | depositpaid     | true       |
      | checkin         | today+30   |
      | checkout        | today+33   |
      | additionalneeds | Dinner     |
    When user calls "UpdateBookingAPI" with "PUT" http request
    Then the response status code should be 200
    And the response should match JSON schema "schemas/booking-schema.json"
    And the booking in the response should match the expected booking

    Examples:
      | auth          |
      | a valid token |
      | basic auth    |

  Scenario: Partially update a booking
    Given an existing booking
    And user is authenticated with a valid token
    And a partial booking payload with the following details:
      | firstname  | Patched |
      | totalprice | 321     |
    When user calls "PartialUpdateBookingAPI" with "PATCH" http request
    Then the response status code should be 200
    And "firstname" in response body is "Patched"
    And "totalprice" in response body is "321"
    And the booking in the response should match the expected booking

  Scenario: Delete a booking
    Given an existing booking
    And user is authenticated with a valid token
    When user calls "DeleteBookingAPI" with "DELETE" http request
    Then the response status code should be 201
    And the response body should be "Created"
    When user calls "GetBookingAPI" with "GET" http request
    Then the response status code should be 404
