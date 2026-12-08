@positive @contract @smoke
Feature: FakerAPI v2 Resource Contracts & Response SLA

  Scenario Outline: Fetch "<resource>" and verify envelope, JSON schema contract, and SLA
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "5"
    When a GET request is sent to the "<resource>" resource
    Then the response HTTP status code should be 200
    And the response content type should be JSON
    And the response time should be under the configured SLA
    And the response envelope should indicate status "OK", code 200, and 5 items
    And the response locale should be "en_US"
    And the response should match the "<resource>" JSON schema

    Examples:
      | resource    |
      | addresses   |
      | books       |
      | companies   |
      | creditCards |
      | images      |
      | persons     |
      | places      |
      | products    |
      | texts       |
      | users       |
