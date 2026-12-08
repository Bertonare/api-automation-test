package com.stockbit.qa.api.steps;

import com.stockbit.qa.api.client.FakerApiClient;
import com.stockbit.qa.api.config.ConfigReader;
import com.stockbit.qa.api.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Cucumber step definitions for FakerAPI v2 contract, boundary, domain, and negative tests.
 */
public class FakerApiSteps {

    private final FakerApiClient apiClient;
    private final ScenarioContext context;

    public FakerApiSteps(FakerApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @Given("the FakerAPI query parameters are reset")
    public void resetQueryParameters() {
        context.clearQueryParams();
    }

    @Given("query parameter {string} is set to {string}")
    public void setQueryParameter(String key, String value) {
        context.putQueryParam(key, value);
    }

    @Given("the following query parameters are set:")
    public void setQueryParametersTable(DataTable dataTable) {
        Map<String, String> params = dataTable.asMap(String.class, String.class);
        params.forEach(context::putQueryParam);
    }

    @When("a GET request is sent to the {string} resource")
    public void sendGetRequest(String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.get(resource, context.getQueryParams());
        context.setCurrentResponse(response);
    }

    @When("a second GET request is sent to the {string} resource for comparison")
    public void sendComparisonGetRequest(String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.get(resource, context.getQueryParams());
        context.setComparisonResponse(response);
    }

    @When("a {string} request is sent to the {string} resource")
    public void sendHttpMethodRequest(String method, String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.sendMethod(method, resource, context.getQueryParams());
        context.setCurrentResponse(response);
    }

    @Then("the response HTTP status code should be {int}")
    public void verifyHttpStatus(int expectedStatus) {
        assertThat(context.getCurrentResponse().getStatusCode())
                .as("HTTP status code for %s", context.getLastEndpoint())
                .isEqualTo(expectedStatus);
    }

    @And("the response content type should be JSON")
    public void verifyJsonContentType() {
        assertThat(context.getCurrentResponse().getContentType())
                .containsIgnoringCase(ContentType.JSON.toString());
    }

    @And("the response time should be under the configured SLA")
    public void verifyResponseTimeSla() {
        long maxMs = ConfigReader.getLong("max.response.time.ms");
        long actualMs = context.getCurrentResponse().timeIn(TimeUnit.MILLISECONDS);
        assertThat(actualMs)
                .as("Response time (ms) for %s", context.getLastEndpoint())
                .isLessThanOrEqualTo(maxMs);
    }

    @And("the response envelope should indicate status {string}, code {int}, and {int} items")
    public void verifyEnvelope(String expectedStatus, int expectedCode, int expectedTotal) {
        Response response = context.getCurrentResponse();
        assertThat(response.jsonPath().getString("status")).isEqualTo(expectedStatus);
        assertThat(response.jsonPath().getInt("code")).isEqualTo(expectedCode);
        assertThat(response.jsonPath().getInt("total")).isEqualTo(expectedTotal);
        assertThat(response.jsonPath().getList("data")).hasSize(expectedTotal);
    }

    @And("the response locale should be {string}")
    public void verifyResponseLocale(String expectedLocale) {
        assertThat(context.getCurrentResponse().jsonPath().getString("locale"))
                .isEqualTo(expectedLocale);
    }

    @And("the response should match the {string} JSON schema")
    public void verifyJsonSchema(String schemaName) {
        String schemaPath = "schemas/" + schemaName + "-schema.json";
        context.getCurrentResponse().then().assertThat()
                .body(matchesJsonSchemaInClasspath(schemaPath));
    }

    @And("both responses should have identical data payloads")
    public void verifyIdenticalPayloads() {
        List<Map<String, Object>> firstData = context.getCurrentResponse().jsonPath().getList("data");
        List<Map<String, Object>> secondData = context.getComparisonResponse().jsonPath().getList("data");
        assertThat(secondData).isEqualTo(firstData);
    }

    @And("the two responses should have different data payloads")
    public void verifyDifferentPayloads() {
        List<Map<String, Object>> firstData = context.getCurrentResponse().jsonPath().getList("data");
        List<Map<String, Object>> secondData = context.getComparisonResponse().jsonPath().getList("data");
        assertThat(secondData).isNotEqualTo(firstData);
    }

    @And("every product should have net_price between {double} and {double}, taxes {int}, and an accurate gross price")
    public void verifyProductPricingMath(double minPrice, double maxPrice, int expectedTaxes) {
        List<Map<String, Object>> products = context.getCurrentResponse().jsonPath()
                .using(JsonPathConfig.jsonPathConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL))
                .getList("data");
        assertThat(products).isNotEmpty();

        BigDecimal min = BigDecimal.valueOf(minPrice);
        BigDecimal max = BigDecimal.valueOf(maxPrice);
        BigDecimal expectedTaxRate = BigDecimal.valueOf(expectedTaxes);

        for (Map<String, Object> product : products) {
            BigDecimal netPrice = new BigDecimal(product.get("net_price").toString());
            BigDecimal taxes = new BigDecimal(product.get("taxes").toString());
            BigDecimal actualGross = new BigDecimal(product.get("price").toString());

            assertThat(netPrice).isBetween(min, max);
            assertThat(taxes).isEqualByComparingTo(expectedTaxRate);

            BigDecimal multiplier = BigDecimal.ONE.add(
                    taxes.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)
            );
            BigDecimal expectedGross = netPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
            assertThat(actualGross).isCloseTo(expectedGross, within(new BigDecimal("0.01")));
        }
    }

    @And("every person should have gender {string}")
    public void verifyPersonGender(String expectedGender) {
        List<String> genders = context.getCurrentResponse().jsonPath().getList("data.gender");
        assertThat(genders).isNotEmpty().allMatch(g -> expectedGender.equalsIgnoreCase(g));
    }

    @And("every person birthday should be between {string} and {string}")
    public void verifyPersonBirthdayRange(String startDateStr, String endDateStr) {
        LocalDate start = LocalDate.parse(startDateStr);
        LocalDate end = LocalDate.parse(endDateStr);
        List<String> birthdays = context.getCurrentResponse().jsonPath().getList("data.birthday");
        assertThat(birthdays).isNotEmpty();

        for (String bday : birthdays) {
            LocalDate parsed = LocalDate.parse(bday);
            assertThat(parsed).isBetween(start, end);
        }
    }

    @And("every image URL should contain {string} and {string}")
    public void verifyImageUrlParts(String partOne, String partTwo) {
        List<String> urls = context.getCurrentResponse().jsonPath().getList("data.url");
        assertThat(urls).isNotEmpty().allSatisfy(url -> {
            assertThat(url).contains(partOne);
            assertThat(url).contains(partTwo);
        });
    }

    @And("each custom item should contain non-null fields:")
    public void verifyCustomSchemaFields(DataTable fieldsTable) {
        List<String> expectedFields = fieldsTable.asList();
        List<Map<String, Object>> items = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(items).isNotEmpty();

        for (Map<String, Object> item : items) {
            assertThat(item).containsKeys(expectedFields.toArray(new String[0]));
            for (String field : expectedFields) {
                assertThat(item.get(field)).as("Field %s", field).isNotNull();
            }
        }
    }

    @And("the error message should be {string}")
    public void verifyErrorMessage(String expectedMessage) {
        assertThat(context.getCurrentResponse().jsonPath().getString("message"))
                .isEqualTo(expectedMessage);
    }

    @Then("the response HTTP status code should be one of {string}")
    public void verifyHttpStatusOneOf(String allowedStatusesCsv) {
        List<Integer> allowed = Arrays.stream(allowedStatusesCsv.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .toList();
        assertThat(context.getCurrentResponse().getStatusCode())
                .as("HTTP status code for %s", context.getLastEndpoint())
                .isIn(allowed);
    }

    @And("all returned items should have sequential IDs starting from 1")
    public void verifySequentialIds() {
        List<Integer> ids = context.getCurrentResponse().jsonPath().getList("data.id");
        assertThat(ids).isNotEmpty();
        for (int i = 0; i < ids.size(); i++) {
            assertThat(ids.get(i)).isEqualTo(i + 1);
        }
    }

    @And("every product should have string category names")
    public void verifyProductCategoriesAreStrings() {
        List<List<Object>> categoriesList = context.getCurrentResponse().jsonPath().getList("data.categories");
        assertThat(categoriesList).isNotEmpty();
        for (List<Object> categories : categoriesList) {
            assertThat(categories).isNotEmpty().allSatisfy(item -> {
                assertThat(item).isInstanceOf(String.class);
                assertThat((String) item).isNotBlank();
            });
        }
    }

    @And("every text content length should be non-empty and at most {int} characters")
    public void verifyTextContentLength(int maxChars) {
        List<String> contents = context.getCurrentResponse().jsonPath().getList("data.content");
        assertThat(contents).isNotEmpty().allSatisfy(content -> {
            assertThat(content).isNotBlank();
            assertThat(content.length()).isLessThanOrEqualTo(maxChars);
        });
    }

    @And("every credit card should have a valid 12-to-19 digit number and MM\\/YY expiration")
    public void verifyCreditCardsFormat() {
        List<Map<String, Object>> cards = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(cards).isNotEmpty().allSatisfy(card -> {
            assertThat(card.get("number").toString()).matches("^[0-9]{12,19}$");
            assertThat(card.get("expiration").toString()).matches("^(0[1-9]|1[0-2])/\\d{2}$");
            assertThat(card.get("owner").toString()).isNotBlank();
        });
    }

    @And("every place should have valid geographic coordinates within global latitude and longitude bounds")
    public void verifyPlacesBounds() {
        List<Map<String, Object>> places = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(places).isNotEmpty().allSatisfy(place -> {
            double lat = ((Number) place.get("latitude")).doubleValue();
            double lon = ((Number) place.get("longitude")).doubleValue();
            assertThat(lat).isBetween(-90.0, 90.0);
            assertThat(lon).isBetween(-180.0, 180.0);
        });
    }

    @And("each rich custom item should have valid uuid, boolean, date, and country values")
    public void verifyCustomRichTypes() {
        List<Map<String, Object>> items = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(items).isNotEmpty().allSatisfy(item -> {
            assertThat(item.get("id").toString())
                    .matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
            assertThat(item.get("active")).isInstanceOf(Boolean.class);
            assertThat(item.get("countryName").toString()).isNotBlank();
            LocalDate.parse(item.get("created").toString());
        });
    }

    @And("each custom item field {string} should be null")
    public void verifyCustomFieldIsNull(String fieldName) {
        List<Map<String, Object>> items = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(items).isNotEmpty().allSatisfy(item ->
                assertThat(item).containsKey(fieldName).extractingByKey(fieldName).isNull()
        );
    }

    @And("each custom item should be an empty array")
    public void verifyCustomItemsEmpty() {
        List<List<Object>> items = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(items).isNotEmpty().allSatisfy(entry -> assertThat(entry).isEmpty());
    }
}
