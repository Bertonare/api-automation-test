@negative @error-handling
Feature: FakerAPI v2 Negative & Unsupported Operation Handling

  Scenario: Requesting a non-existent resource returns 404 Resource not found
    Given the FakerAPI query parameters are reset
    When a GET request is sent to the "nonexistent" resource
    Then the response HTTP status code should be 404
    And the response content type should be JSON
    And the error message should be "Resource not found"

  Scenario Outline: Unsupported HTTP write methods on read-only resource return 405
    Given the FakerAPI query parameters are reset
    When a "<method>" request is sent to the "users" resource
    Then the response HTTP status code should be 405

    Examples:
      | method |
      | POST   |
      | PUT    |
      | DELETE |
