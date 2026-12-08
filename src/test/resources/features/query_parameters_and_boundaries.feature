@boundaries @parameters
Feature: FakerAPI v2 Query Parameter Boundaries, Determinism & Localization

  @positive
  Scenario: Omitting _quantity falls back to the default size of 10
    Given the FakerAPI query parameters are reset
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 10 items

  @positive
  Scenario: Minimum valid _quantity=1 returns 1 item with ID 1
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "1"
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 1 items
    And all returned items should have sequential IDs starting from 1

  @positive
  Scenario: Identical _seed returns deterministic identical data across calls
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 3     |
      | _seed     | 98765 |
    When a GET request is sent to the "users" resource
    And a second GET request is sent to the "users" resource for comparison
    Then the response HTTP status code should be 200
    And both responses should have identical data payloads

  @positive
  Scenario: Different _seed values produce distinct datasets
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 3   |
      | _seed     | 111 |
    When a GET request is sent to the "users" resource
    Given query parameter "_seed" is set to "222"
    When a second GET request is sent to the "users" resource for comparison
    Then the two responses should have different data payloads

  @positive
  Scenario Outline: Supported _locale values localize generated person data
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 2        |
      | _locale   | <locale> |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And the response locale should be "<locale>"
    And the response should match the "persons" JSON schema

    Examples:
      | locale |
      | id_ID  |
      | fr_FR  |
      | ja_JP  |

  @negative
  Scenario Outline: Out-of-bounds or non-numeric _quantity values are safely clamped or defaulted
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "<requested>"
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and <expected> items

    Examples:
      | requested | expected |
      | 0         | 10       |
      | -1        | 10       |
      | abc       | 10       |
      | 1001      | 1000     |

  @negative
  Scenario: Unsupported _locale gracefully falls back to en_US
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 2     |
      | _locale   | xx_YY |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And the response locale should be "en_US"
    And the response should match the "persons" JSON schema
