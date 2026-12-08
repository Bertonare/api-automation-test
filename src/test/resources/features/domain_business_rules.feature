@domain @functional
Feature: FakerAPI v2 Domain Filters, Calculations & Custom Schemas

  Scenario: Products filter enforces net price bounds and computes gross price with tax
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity  | 10  |
      | _price_min | 100 |
      | _price_max | 200 |
      | _taxes     | 10  |
    When a GET request is sent to the "products" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 10 items
    And every product should have net_price between 100.0 and 200.0, taxes 10, and an accurate gross price

  Scenario: Persons gender filter returns only matching gender
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 5      |
      | _gender   | female |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And every person should have gender "female"

  Scenario: Persons birthday range filter constrains generated birthdates
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity       | 5          |
      | _birthday_start | 2000-01-01 |
      | _birthday_end   | 2005-12-31 |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And every person birthday should be between "2000-01-01" and "2005-12-31"

  Scenario: Images endpoint respects custom dimensions and theme type
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 3       |
      | _width    | 300     |
      | _height   | 200     |
      | _type     | pokemon |
    When a GET request is sent to the "images" resource
    Then the response HTTP status code should be 200
    And every image URL should contain "300/200" and "pokemon"

  Scenario: Custom endpoint dynamically generates requested fields
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity    | 3      |
      | fullName     | name   |
      | contactEmail | email  |
      | score        | number |
    When a GET request is sent to the "custom" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 3 items
    And each custom item should contain non-null fields:
      | fullName     |
      | contactEmail |
      | score        |
