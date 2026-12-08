@boundaries @parameters
Feature: FakerAPI v2 Query Parameter Boundaries, Determinism & Localization

  Scenario: Omitting _quantity falls back to the default size of 10
    Given the FakerAPI query parameters are reset
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 10 items

  Scenario Outline: Quantity parameter boundaries and invalid values
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "<requested>"
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and <expected> items

    Examples:
      | requested | expected |
      | 1         | 1        |
      | 0         | 10       |
      | -1        | 10       |
      | 1001      | 1000     |

  Scenario: Identical _seed returns deterministic identical data across calls
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 3     |
      | _seed     | 98765 |
    When a GET request is sent to the "users" resource
    And a second GET request is sent to the "users" resource for comparison
    Then the response HTTP status code should be 200
    And both responses should have identical data payloads

  Scenario: Different _seed values produce distinct datasets
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 3   |
      | _seed     | 111 |
    When a GET request is sent to the "users" resource
    Given query parameter "_seed" is set to "222"
    When a second GET request is sent to the "users" resource for comparison
    Then the two responses should have different data payloads

  Scenario Outline: Locale parameter behavior for supported and unsupported locales
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 2        |
      | _locale   | <locale> |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And the response locale should be "<expected_locale>"
    And the response should match the "persons" JSON schema

    Examples:
      | locale | expected_locale |
      | id_ID  | id_ID           |
      | xx_YY  | en_US           |
