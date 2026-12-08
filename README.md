# FakerAPI v2 Automation Test Suite

Automated API test suite targeting [FakerAPI v2](https://fakerapi.it) built with **Java 17**, **REST Assured**, **Cucumber BDD**, **JUnit 5**, and **JSON Schema Validator**.

---

## Architecture & Design Patterns

- **Service Object / API Client Pattern** (`FakerApiClient`): Decouples HTTP transport and resource path normalization from BDD step definitions.
- **Factory Pattern** (`RequestSpecFactory`): Centralizes base URI, content negotiation headers, and configurable request logging.
- **Scenario Context + Dependency Injection** (`ScenarioContext` via `cucumber-picocontainer`): Shares per-scenario query parameters and comparison responses safely without static state.
- **Externalized Configuration** (`ConfigReader`): Reads `src/test/resources/config.properties` with `-D` JVM system-property overrides (e.g. `-Dmax.response.time.ms=3000`).
- **Contract-First Validation**: Dedicated Draft-07 JSON schemas per resource under `src/test/resources/schemas/`.

---

## Project Structure

```text
api-automation/
├── pom.xml
├── README.md
└── src/test/
    ├── java/com/stockbit/qa/api/
    │   ├── client/
    │   │   ├── FakerApiClient.java
    │   │   └── RequestSpecFactory.java
    │   ├── config/
    │   │   └── ConfigReader.java
    │   ├── context/
    │   │   └── ScenarioContext.java
    │   ├── hooks/
    │   │   └── ApiHooks.java
    │   ├── runners/
    │   │   └── CucumberApiTestRunner.java
    │   └── steps/
    │       └── FakerApiSteps.java
    └── resources/
        ├── config.properties
        ├── junit-platform.properties
        ├── features/
        │   ├── resources_contract.feature
        │   ├── query_parameters_and_boundaries.feature
        │   ├── domain_business_rules.feature
        │   └── negative_and_error_handling.feature
        └── schemas/
            ├── addresses-schema.json
            ├── books-schema.json
            ├── companies-schema.json
            ├── creditCards-schema.json
            ├── envelope-schema.json
            ├── images-schema.json
            ├── persons-schema.json
            ├── places-schema.json
            ├── products-schema.json
            ├── texts-schema.json
            └── users-schema.json
```

---

## Prerequisites & Tools Required

| Tool | Minimum Version | Purpose |
| :--- | :--- | :--- |
| **Java JDK** | 17+ | Compile and run tests |
| **Apache Maven** | 3.8+ | Dependency management and test execution |
| **Internet Access** | — | Reach `https://fakerapi.it/api/v2` |

---

## Setup & Run Instructions

1. Clone this repository and enter the project directory:
   ```bash
   git clone <your-api-automation-repo-url>
   cd api-automation
   ```

2. Run the full test suite:
   ```bash
   mvn clean test
   ```

3. Run filtered scenarios by Cucumber tag:
   ```bash
   mvn test -Dcucumber.filter.tags="@smoke"
   mvn test -Dcucumber.filter.tags="@domain"
   mvn test -Dcucumber.filter.tags="@boundaries"
   mvn test -Dcucumber.filter.tags="@negative"
   ```

4. Override configuration properties at runtime:
   ```bash
   mvn test -Dmax.response.time.ms=3000 -Dlog.requests=true
   ```

---

## Test Coverage Summary

| Feature File | Scenarios Covered |
| :--- | :--- |
| `resources_contract.feature` | Contract & JSON schema validation + response SLA across all 10 standard resources (`addresses`, `books`, `companies`, `creditCards`, `images`, `persons`, `places`, `products`, `texts`, `users`). |
| `query_parameters_and_boundaries.feature` | Default `_quantity` (`10`), min/max/invalid quantity boundaries (`1`, `0`, `-1`, `1001` capped at `1000`), `_seed` determinism vs. distinct seeds, `_locale=id_ID` localization & unsupported locale fallback. |
| `domain_business_rules.feature` | Product net price range + gross price tax calculation (`price = net_price * (1 + taxes/100)`), person gender & birthday range filters, image dimensions/theme URL rules, `/custom` dynamic schema generation. |
| `negative_and_error_handling.feature` | HTTP `404` on unknown resource and HTTP `405` on unsupported write methods (`POST`, `PUT`, `DELETE`). |

---

## Test Reports & Evidence

After running `mvn clean test`, reports are generated at:
- **Cucumber HTML Report**: `target/reports/cucumber-report.html`
- **Cucumber JSON Report**: `target/reports/cucumber-report.json`
- **Archived Run Evidence**: `evidence/` (execution log & screenshots/HTML report snapshot)
