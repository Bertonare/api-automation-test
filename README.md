# FakerAPI v2 Automation Test Suite

Automated API test suite targeting [FakerAPI v2](https://fakerapi.it) built with **Java 17**, **REST Assured**, **Cucumber BDD**, **JUnit 5**, and **JSON Schema Validator**, supporting **split Positive / Negative / Smoke test runners**.

---

## Architecture & Design Patterns

- **Service Object / API Client Pattern** (`FakerApiClient`): Decouples HTTP transport (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) and resource path normalization from BDD step definitions.
- **Factory Pattern** (`RequestSpecFactory`): Centralizes base URI, content negotiation headers, and configurable request logging.
- **Scenario Context + Dependency Injection** (`ScenarioContext` via `cucumber-picocontainer`): Shares per-scenario query parameters and comparison responses safely without static state.
- **Externalized Configuration** (`ConfigReader`): Reads `src/test/resources/config.properties` with `-D` JVM system-property overrides (e.g. `-Dmax.response.time.ms=10000`).
- **Contract-First Validation**: Dedicated Draft-07 JSON schemas per resource under `src/test/resources/schemas/`.
- **Split Test Runners**: Dedicated JUnit Platform `@Suite` classes (`PositiveTestRunner`, `NegativeTestRunner`, `SmokeTestRunner`, `CucumberApiTestRunner`) paired with Maven profiles.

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
    │   │   ├── CucumberApiTestRunner.java   # Full suite (default)
    │   │   ├── PositiveTestRunner.java      # @positive scenarios only
    │   │   ├── NegativeTestRunner.java      # @negative scenarios only
    │   │   └── SmokeTestRunner.java         # @smoke contract scenarios only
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
            └── *-schema.json (11 schemas)
```

---

## Prerequisites & Tools Required

| Tool | Minimum Version | Purpose |
| :--- | :--- | :--- |
| **Java JDK** | 17+ | Compile and run tests |
| **Apache Maven** | 3.8+ | Dependency management and test execution |
| **Internet Access** | — | Reach `https://fakerapi.it/api/v2` |

---

## Setup & Run Instructions (Full & Split Runners)

1. Clone this repository and enter the project directory:
   ```bash
   git clone https://github.com/Bertonare/api-automation-test.git
   cd api-automation-test
   ```

2. **Run the Full Suite** (`CucumberApiTestRunner`):
   ```bash
   mvn clean test
   ```

3. **Run Split Runners via Maven Profiles** *(recommended — outputs separate HTML/JSON reports)*:
   ```bash
   mvn test -Ppositive   # Runs @positive only -> target/reports/positive-report.html
   mvn test -Pnegative   # Runs @negative only -> target/reports/negative-report.html
   mvn test -Psmoke      # Runs @smoke only    -> target/reports/smoke-report.html
   ```

4. **Run Split Runners Directly via `-Dtest=` or IDE**:
   ```bash
   mvn test -Dtest=PositiveTestRunner
   mvn test -Dtest=NegativeTestRunner
   mvn test -Dtest=SmokeTestRunner
   ```
   Or open `PositiveTestRunner.java` / `NegativeTestRunner.java` / `SmokeTestRunner.java` in VS Code or IntelliJ and click **Run**.

5. **Run Custom Tag Combinations or Override SLA**:
   ```bash
   mvn test -Dcucumber.filter.tags="@domain and @positive"
   mvn test -Dmax.response.time.ms=10000 -Dlog.requests=true
   ```

---

## Test Coverage Summary (43 Scenarios: 29 Positive + 14 Negative)

| Suite / Tag | Coverage |
| :--- | :--- |
| **`@positive`** (`PositiveTestRunner` / `-Ppositive`) | Contract & JSON schema validation across all 10 resources + SLA; `products` net/tax/gross BigDecimal math & `_categories_type=string`; `persons` gender (`female`/`male`) & birthday range filters; `images` theme/size URLs; `texts` `_characters` length limit; `creditCards` Luhn-digit & `MM/YY` checks; `places` lat/lon bounds; sequential `id` ordering; `_seed` determinism & uniqueness; multi-locale (`id_ID`, `fr_FR`, `ja_JP`); `/custom` standard & rich types (`uuid`, `boolean`, `date`, `country`). |
| **`@negative`** (`NegativeTestRunner` / `-Pnegative`) | HTTP `404` on unknown resource (`/nonexistent`) and nested invalid path (`/users/123`); HTTP `405` on unsupported write methods (`POST`, `PUT`, `PATCH`, `DELETE`); out-of-bounds/non-numeric `_quantity` clamping & defaults (`0`, `-1`, `abc`, `1001`); unsupported `_locale=xx_YY` fallback to `en_US`; inverted birthday range (`_birthday_start > _birthday_end`); `/custom` unknown field type null handling & empty parameter arrays. |

---

## Test Reports & Evidence

- **Full Suite Report**: `target/reports/cucumber-report.html` (and archived in `evidence/cucumber-report.html`)
- **Split Profile Reports**: `target/reports/positive-report.html`, `target/reports/negative-report.html`, `target/reports/smoke-report.html`
- **Maven Execution Log**: `evidence/mvn-test-execution.log`
