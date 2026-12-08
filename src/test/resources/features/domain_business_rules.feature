@positive @domain @functional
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

  Scenario: Products categories type parameter switches categories to string labels
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity        | 3      |
      | _categories_type | string |
    When a GET request is sent to the "products" resource
    Then the response HTTP status code should be 200
    And every product should have string category names

  Scenario Outline: Gender filter returns only matching gender on persons and users
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity | 5        |
      | _gender   | <gender> |
    When a GET request is sent to the "persons" resource
    Then the response HTTP status code should be 200
    And every person should have gender "<gender>"

    Examples:
      | gender |
      | female |
      | male   |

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

  Scenario: Texts endpoint respects requested character limit
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity   | 3   |
      | _characters | 250 |
    When a GET request is sent to the "texts" resource
    Then the response HTTP status code should be 200
    And every text content length should be non-empty and at most 250 characters

  Scenario: Credit cards endpoint returns valid card numbers and MM/YY expirations
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "5"
    When a GET request is sent to the "creditCards" resource
    Then the response HTTP status code should be 200
    And every credit card should have a valid 12-to-19 digit number and MM/YY expiration

  Scenario: Places endpoint returns valid global latitude and longitude coordinates
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "5"
    When a GET request is sent to the "places" resource
    Then the response HTTP status code should be 200
    And every place should have valid geographic coordinates within global latitude and longitude bounds

  Scenario: Sequential IDs are assigned consistently across requested users
    Given the FakerAPI query parameters are reset
    And query parameter "_quantity" is set to "5"
    When a GET request is sent to the "users" resource
    Then the response HTTP status code should be 200
    And all returned items should have sequential IDs starting from 1

  Scenario: Custom endpoint dynamically generates requested standard and rich field types
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity    | 3       |
      | fullName     | name    |
      | contactEmail | email   |
      | score        | number  |
    When a GET request is sent to the "custom" resource
    Then the response HTTP status code should be 200
    And the response envelope should indicate status "OK", code 200, and 3 items
    And each custom item should contain non-null fields:
      | fullName     |
      | contactEmail |
      | score        |

  Scenario: Custom endpoint generates typed uuid, boolean, date, and country fields
    Given the FakerAPI query parameters are reset
    And the following query parameters are set:
      | _quantity   | 3       |
      | id          | uuid    |
      | active      | boolean |
      | countryName | country |
      | created     | date    |
    When a GET request is sent to the "custom" resource
    Then the response HTTP status code should be 200
    And each rich custom item should have valid uuid, boolean, date, and country values
