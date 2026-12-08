@negative @error-handling
Feature: FakerAPI v2 Negative & Unsupported Operation Handling

  Scenario: Requesting a non-existent resource returns 404 Resource not found
    Given the FakerAPI query parameters are reset
    When a GET request is sent to the "nonexistent" resource
    Then the response HTTP status code should be 404
    And the response content type should be JSON
    And the error message should be "Resource not found"

  Scenario: Requesting a nested item path on stateless resource returns 404
    Given the FakerAPI query parameters are reset
    When a GET request is sent to the "users/123" resource
    Then the response HTTP status code should be 404

  Scenario Outline: Unsupported HTTP write methods on read-only resource return 405
    Given the FakerAPI query parameters are reset
    When a "<method>" request is sent to the "users" resource
    Then the response HTTP status code should be 405

    Examples:
      | method |
      | POST   |
      | PUT    |
      | PATCH  |
      | DELETE |

  Scenario: Inverted birthday range (_birthday_start after _birthday_end) fails server validation
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity       | 2          |
      | _birthday_start | 2020-01-01 |
      | _birthday_end   | 2000-01-01 |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be one of "400, 422, 500"

  Scenario: Custom endpoint with unknown field type returns null value for that field
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 2                |
      | badField  | unknown_type_xyz |
    When a GET request is sent to the "custom" resource
    Then the response HTTP status code should be 200
    And each custom item field "badField" should be null

  Scenario: Custom endpoint with no schema field parameters returns empty item arrays
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "2"
    When a GET request is sent to the "custom" resource
    Then the response HTTP status code should be 200
    And each custom item should be an empty array
